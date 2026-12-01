package com.example.a040a31consumoapis.data

import com.example.a040a31consumoapis.data.remote.PokeApiService
import com.example.a040a31consumoapis.domain.Pokemon
import com.example.a040a31consumoapis.domain.PokemonSummary

/**
 * Reads Pokémon data from PokéAPI and hands the screens UI-ready models.
 *
 * Deliberately stateless: page bookkeeping belongs to the ViewModel, so this class stays
 * trivially testable with a fake [PokeApiService].
 */
class PokemonRepository(private val service: PokeApiService) {

    suspend fun loadSummaries(limit: Int = PAGE_SIZE, offset: Int = 0): List<PokemonSummary> =
        service.getPokemonPage(limit = limit, offset = offset).results.mapNotNull { resource ->
            val id = resource.idFromUrl() ?: return@mapNotNull null
            PokemonSummary(id = id, name = resource.name, spriteUrl = artworkUrl(id))
        }

    suspend fun loadDetail(name: String): Pokemon =
        service.getPokemon(name.trim().lowercase().replace(' ', '-')).toDomain()

    companion object {
        /** 20 rows fit a phone screen roughly twice: cheap first load, quick scroll down. */
        const val PAGE_SIZE = 20
    }
}
