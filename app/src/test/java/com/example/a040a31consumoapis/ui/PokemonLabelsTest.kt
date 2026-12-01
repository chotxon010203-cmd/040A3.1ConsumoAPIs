package com.example.a040a31consumoapis.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** The Spanish wording of the names PokéAPI returns in English. */
class PokemonLabelsTest {

    @Test
    fun `translates every stat PokéAPI reports`() {
        assertEquals("PS", statLabel("hp"))
        assertEquals("Ataque", statLabel("attack"))
        assertEquals("Defensa", statLabel("defense"))
        assertEquals("Ataque especial", statLabel("special-attack"))
        assertEquals("Defensa especial", statLabel("special-defense"))
        assertEquals("Velocidad", statLabel("speed"))
    }

    @Test
    fun `translates the types in use and falls back for unknown ones`() {
        assertEquals("Fuego", typeLabel("fire"))
        assertEquals("Volador", typeLabel("flying"))
        assertEquals("Eléctrico", typeLabel("electric"))
        assertEquals("Dragón", typeLabel("dragon"))
        assertEquals("Acero", typeLabel("steel"))
        // A type added by the API later must still render something readable.
        assertEquals("Cosmic", typeLabel("cosmic"))
    }
}
