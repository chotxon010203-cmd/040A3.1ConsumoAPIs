package com.example.a040a31consumoapis.data.remote

import com.example.a040a31consumoapis.data.remote.dto.PokemonDetailResponse
import com.example.a040a31consumoapis.data.remote.dto.PokemonListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit description of the two PokéAPI endpoints the app consumes.
 * https://pokeapi.co/docs/v2#pokemon
 */
interface PokeApiService {

    /** Paginated index: names and urls only. */
    @GET("pokemon")
    suspend fun getPokemonPage(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
    ): PokemonListResponse

    /** Full record of one Pokémon, by name (`pikachu`) or by dex number (`25`). */
    @GET("pokemon/{name}")
    suspend fun getPokemon(@Path("name") name: String): PokemonDetailResponse
}
