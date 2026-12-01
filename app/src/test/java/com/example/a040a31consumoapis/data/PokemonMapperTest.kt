package com.example.a040a31consumoapis.data

import com.example.a040a31consumoapis.data.remote.dto.NamedApiResource
import com.example.a040a31consumoapis.data.remote.dto.PokemonDetailResponse
import com.example.a040a31consumoapis.domain.PokemonAbility
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pins the translation from PokéAPI's payload to the model the screens draw.
 * The JSON below is a trimmed copy of a real `GET /api/v2/pokemon/pikachu` answer.
 */
class PokemonMapperTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `maps the pikachu payload to the domain model`() {
        val dto = json.decodeFromString<PokemonDetailResponse>(PIKACHU_JSON)

        val pokemon = dto.toDomain()

        assertEquals(25, pokemon.id)
        assertEquals("Pikachu", pokemon.displayName)
        assertEquals("#025", pokemon.number)
        assertEquals(listOf("electric"), pokemon.types)
        assertEquals(
            listOf(PokemonAbility("static", isHidden = false), PokemonAbility("lightning-rod", isHidden = true)),
            pokemon.abilities,
        )
        assertEquals(0.4, pokemon.heightMetres, 0.0001)
        assertEquals(6.0, pokemon.weightKilograms, 0.0001)
        assertEquals("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png", pokemon.spriteUrl)
    }

    @Test
    fun `keeps the stat order and raw names`() {
        val pokemon = json.decodeFromString<PokemonDetailResponse>(PIKACHU_JSON).toDomain()

        assertEquals(listOf("hp", "attack", "special-attack"), pokemon.stats.map { it.name })
        assertEquals(listOf(35, 55, 50), pokemon.stats.map { it.baseValue })
        assertEquals(35f / 255f, pokemon.stats.first().progress, 0.0001f)
    }

    @Test
    fun `reads the dex number out of a resource url`() {
        assertEquals(25, NamedApiResource("pikachu", "https://pokeapi.co/api/v2/pokemon/25/").idFromUrl())
        assertNull(NamedApiResource("pikachu", "https://pokeapi.co/api/v2/pokemon/pikachu/").idFromUrl())
    }

    @Test
    fun `prefers the official artwork over the low-resolution sprite`() {
        val dto = json.decodeFromString<PokemonDetailResponse>(
            """{"id":1,"name":"bulbasaur","sprites":{"front_default":"https://example.test/1.png"}}""",
        )

        assertEquals(artworkUrl(1), dto.toDomain().spriteUrl)
    }

    @Test
    fun `falls back to the payload sprite when the id is unusable`() {
        val dto = json.decodeFromString<PokemonDetailResponse>(
            """{"id":0,"name":"missingno","sprites":{"front_default":"https://example.test/0.png"}}""",
        )

        assertEquals("https://example.test/0.png", dto.toDomain().spriteUrl)
    }

    @Test
    fun `has no sprite when neither source is available`() {
        val noSpritesNode = json.decodeFromString<PokemonDetailResponse>("""{"id":0,"name":"missingno"}""")

        assertNull(noSpritesNode.toDomain().spriteUrl)
    }

    private companion object {
        val PIKACHU_JSON = """
            {
              "id": 25,
              "name": "pikachu",
              "height": 4,
              "weight": 60,
              "sprites": {
                "front_default": "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
                "front_shiny": "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/shiny/25.png"
              },
              "types": [
                { "slot": 1, "type": { "name": "electric", "url": "https://pokeapi.co/api/v2/type/13/" } }
              ],
              "abilities": [
                { "slot": 1, "is_hidden": false, "ability": { "name": "static", "url": "https://pokeapi.co/api/v2/ability/9/" } },
                { "slot": 3, "is_hidden": true, "ability": { "name": "lightning-rod", "url": "https://pokeapi.co/api/v2/ability/31/" } }
              ],
              "stats": [
                { "base_stat": 35, "effort": 0, "stat": { "name": "hp", "url": "https://pokeapi.co/api/v2/stat/1/" } },
                { "base_stat": 55, "effort": 0, "stat": { "name": "attack", "url": "https://pokeapi.co/api/v2/stat/2/" } },
                { "base_stat": 50, "effort": 0, "stat": { "name": "special-attack", "url": "https://pokeapi.co/api/v2/stat/4/" } }
              ]
            }
        """.trimIndent()
    }
}
