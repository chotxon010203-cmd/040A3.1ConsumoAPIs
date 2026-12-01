package com.example.a040a31consumoapis.ui

import com.example.a040a31consumoapis.domain.toDisplayName

/**
 * Spanish labels for the names PokéAPI returns in English.
 *
 * Kept out of the mapper so the data layer stays language-agnostic and these rules can be tested
 * without Android.
 */
fun statLabel(rawName: String): String = when (rawName.lowercase()) {
    "hp" -> "PS"
    "attack" -> "Ataque"
    "defense" -> "Defensa"
    "special-attack" -> "Ataque especial"
    "special-defense" -> "Defensa especial"
    "speed" -> "Velocidad"
    else -> rawName.toDisplayName()
}

fun typeLabel(rawName: String): String = when (rawName.lowercase()) {
    "normal" -> "Normal"
    "fire" -> "Fuego"
    "water" -> "Agua"
    "electric" -> "Eléctrico"
    "grass" -> "Planta"
    "ice" -> "Hielo"
    "fighting" -> "Lucha"
    "poison" -> "Veneno"
    "ground" -> "Tierra"
    "flying" -> "Volador"
    "psychic" -> "Psíquico"
    "bug" -> "Bicho"
    "rock" -> "Roca"
    "ghost" -> "Fantasma"
    "dragon" -> "Dragón"
    "dark" -> "Siniestro"
    "steel" -> "Acero"
    "fairy" -> "Hada"
    else -> rawName.toDisplayName()
}
