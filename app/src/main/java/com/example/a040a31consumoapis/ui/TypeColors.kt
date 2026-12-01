package com.example.a040a31consumoapis.ui

import androidx.compose.ui.graphics.Color

/**
 * Official-ish type colours, matching the ones PokéAPI users expect to see.
 * Unknown types (the API keeps adding them) fall back to a neutral grey.
 */
fun typeColor(type: String): Color = when (type.lowercase()) {
    "normal" -> Color(0xFF9FA19F)
    "fire" -> Color(0xFFE62829)
    "water" -> Color(0xFF2980EF)
    "electric" -> Color(0xFFFAC000)
    "grass" -> Color(0xFF3FA129)
    "ice" -> Color(0xFF3FD8FF)
    "fighting" -> Color(0xFFFF8000)
    "poison" -> Color(0xFF9141CB)
    "ground" -> Color(0xFF915121)
    "flying" -> Color(0xFF81B9EF)
    "psychic" -> Color(0xFFEF4179)
    "bug" -> Color(0xFF91A119)
    "rock" -> Color(0xFFAFA981)
    "ghost" -> Color(0xFF704170)
    "dragon" -> Color(0xFF5060E1)
    "dark" -> Color(0xFF624D4E)
    "steel" -> Color(0xFF60A1B8)
    "fairy" -> Color(0xFFEF70EF)
    else -> Color(0xFF6B6B6B)
}
