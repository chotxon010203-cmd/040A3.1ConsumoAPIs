package com.example.a040a31consumoapis.domain

/**
 * A Pokémon as this app presents it.
 *
 * Textual fields keep the raw API names (`fire`, `special-attack`): turning them into Spanish
 * labels is a presentation concern and lives in the UI layer (see `ui/PokemonLabels.kt`).
 */
data class Pokemon(
    val id: Int,
    val name: String,
    val spriteUrl: String?,
    val types: List<String>,
    val abilities: List<PokemonAbility>,
    val heightMetres: Double,
    val weightKilograms: Double,
    val stats: List<PokemonStat>,
) {
    val displayName: String = name.toDisplayName()
    val number: String = formatDexNumber(id)
}

/** One ability of a Pokémon; hidden abilities are shown with a suffix in the detail screen. */
data class PokemonAbility(val name: String, val isHidden: Boolean) {
    val displayName: String = name.toDisplayName()
}

/** One base stat, already normalised for the progress bar. */
data class PokemonStat(val name: String, val baseValue: Int) {
    /** 255 is the highest base stat PokéAPI reports, so it makes a stable bar scale. */
    val progress: Float = (baseValue / MAX_BASE_STAT).coerceIn(0f, 1f)

    private companion object {
        const val MAX_BASE_STAT = 255f
    }
}

/** A row of the Pokédex list; the detail endpoint is fetched only when the row is opened. */
data class PokemonSummary(
    val id: Int,
    val name: String,
    val spriteUrl: String?,
) {
    val displayName: String = name.toDisplayName()
    val number: String = formatDexNumber(id)
}

/** `mr-mime` becomes `Mr Mime`, `special-attack` becomes `Special Attack`. */
fun String.toDisplayName(): String =
    split('-', ' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word -> word.replaceFirstChar { character -> character.uppercaseChar() } }

fun formatDexNumber(id: Int): String = "#" + id.toString().padStart(3, '0')
