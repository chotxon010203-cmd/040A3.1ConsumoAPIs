package com.example.a040a31consumoapis.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs of the two PokéAPI endpoints this app uses.
 *
 * PokéAPI answers with far more fields than the app needs, so every property has a default
 * and the JSON parser ignores unknown keys: a server-side addition never breaks the app.
 */

/** `GET /api/v2/pokemon?limit=20&offset=0` */
@Serializable
data class PokemonListResponse(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<NamedApiResource> = emptyList(),
)

/** `GET /api/v2/pokemon/{name}` */
@Serializable
data class PokemonDetailResponse(
    val id: Int = 0,
    val name: String = "",
    val height: Int = 0,
    val weight: Int = 0,
    val sprites: Sprites = Sprites(),
    val types: List<TypeSlot> = emptyList(),
    val abilities: List<AbilitySlot> = emptyList(),
    val stats: List<StatSlot> = emptyList(),
)

/** A reference by name plus the API url that holds its id, e.g. `.../pokemon/25/`. */
@Serializable
data class NamedApiResource(
    val name: String = "",
    val url: String = "",
)

@Serializable
data class Sprites(
    @SerialName("front_default") val frontDefault: String? = null,
)

@Serializable
data class TypeSlot(
    val slot: Int = 0,
    val type: NamedApiResource = NamedApiResource(),
)

@Serializable
data class AbilitySlot(
    val slot: Int = 0,
    @SerialName("is_hidden") val isHidden: Boolean = false,
    val ability: NamedApiResource = NamedApiResource(),
)

@Serializable
data class StatSlot(
    @SerialName("base_stat") val baseStat: Int = 0,
    val effort: Int = 0,
    val stat: NamedApiResource = NamedApiResource(),
)
