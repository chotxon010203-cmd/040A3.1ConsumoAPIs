package com.example.a040a31consumoapis.data

import com.example.a040a31consumoapis.data.remote.dto.NamedApiResource
import com.example.a040a31consumoapis.data.remote.dto.PokemonDetailResponse
import com.example.a040a31consumoapis.domain.Pokemon
import com.example.a040a31consumoapis.domain.PokemonAbility
import com.example.a040a31consumoapis.domain.PokemonStat

/**
 * Squared-off artwork lives on PokeAPI/sprites and is addressed by dex number, which the list
 * endpoint already gives us inside each resource url: no extra request per row.
 */
private const val ARTWORK_BASE_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork"

fun artworkUrl(id: Int): String = "$ARTWORK_BASE_URL/$id.png"

/** `https://pokeapi.co/api/v2/pokemon/25/` -> `25`; `null` when the url is not numeric. */
fun NamedApiResource.idFromUrl(): Int? = url.trimEnd('/').substringAfterLast('/').toIntOrNull()

/**
 * Payload -> app model. Names are passed through untouched, in the order PokéAPI defines them by
 * `slot`, so the screens can label them in the user's language.
 */
fun PokemonDetailResponse.toDomain(): Pokemon = Pokemon(
    id = id,
    name = name,
    // The official artwork is the same image the list rows show; the payload's
    // front_default is a low-resolution sprite and only serves as a fallback.
    spriteUrl = if (id > 0) artworkUrl(id) else sprites.frontDefault,
    types = types.sortedBy { it.slot }.map { slot -> slot.type.name },
    abilities = abilities.sortedBy { it.slot }.map { slot ->
        PokemonAbility(name = slot.ability.name, isHidden = slot.isHidden)
    },
    heightMetres = height / 10.0,
    weightKilograms = weight / 10.0,
    stats = stats.map { slot -> PokemonStat(name = slot.stat.name, baseValue = slot.baseStat) },
)
