package com.example.a040a31consumoapis.ui

import com.example.a040a31consumoapis.data.PokemonRepository
import com.example.a040a31consumoapis.data.remote.PokeApiService
import com.example.a040a31consumoapis.data.remote.dto.NamedApiResource
import com.example.a040a31consumoapis.data.remote.dto.PokemonDetailResponse
import com.example.a040a31consumoapis.data.remote.dto.PokemonListResponse
import com.example.a040a31consumoapis.data.remote.dto.TypeSlot
import java.io.IOException
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Pins the loading/error transitions the screens depend on. */
class PokedexViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `refresh publishes the first page`() = runTest(mainDispatcherRule.dispatcher) {
        val viewModel = pokedexViewModel()

        assertTrue(viewModel.state.value.isRefreshing)

        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isRefreshing)
        assertEquals(listOf("bulbasaur", "ivysaur"), state.items.map { it.name })
        assertEquals("#001", state.items.first().number)
        assertNull(state.error)
        // Two rows are fewer than a full page, so there is nothing left to request.
        assertFalse(state.hasMore)
    }

    @Test
    fun `refresh exposes an offline error when the api is unreachable`() =
        runTest(mainDispatcherRule.dispatcher) {
            val viewModel = pokedexViewModel(failure = IOException("no network"))

            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(PokedexError.OFFLINE, state.error)
            assertTrue(state.items.isEmpty())
            assertFalse(state.isRefreshing)
        }

    @Test
    fun `openDetail publishes the pokemon and closeDetail clears it`() =
        runTest(mainDispatcherRule.dispatcher) {
            val viewModel = pokedexViewModel()
            advanceUntilIdle()

            viewModel.openDetail("pikachu")
            assertEquals("pikachu", viewModel.state.value.detail?.name)
            assertTrue(viewModel.state.value.detail?.isLoading == true)

            advanceUntilIdle()
            assertEquals("Pikachu", viewModel.state.value.detail?.pokemon?.displayName)

            viewModel.closeDetail()
            assertNull(viewModel.state.value.detail)
        }

    private fun pokedexViewModel(failure: Throwable? = null) =
        PokedexViewModel(PokemonRepository(FakePokeApiService(failure = failure)))
}

/**
 * Stands in for PokéAPI: one page of two Pokémon and one detail record, or a thrown
 * [failure] so the error path can be driven without a network.
 */
private class FakePokeApiService(
    private val failure: Throwable? = null,
) : PokeApiService {

    private var pageRequests = 0

    override suspend fun getPokemonPage(limit: Int, offset: Int): PokemonListResponse {
        failure?.let { throw it }
        val page = pages.getOrElse(pageRequests) { PokemonListResponse() }
        pageRequests += 1
        return page
    }

    override suspend fun getPokemon(name: String): PokemonDetailResponse {
        failure?.let { throw it }
        return detail
    }

    private companion object {
        val pages = listOf(
            PokemonListResponse(
                count = 1302,
                next = "https://pokeapi.co/api/v2/pokemon?offset=20&limit=20",
                results = listOf(
                    NamedApiResource("bulbasaur", "https://pokeapi.co/api/v2/pokemon/1/"),
                    NamedApiResource("ivysaur", "https://pokeapi.co/api/v2/pokemon/2/"),
                ),
            ),
        )

        val detail = PokemonDetailResponse(
            id = 25,
            name = "pikachu",
            height = 4,
            weight = 60,
            types = listOf(TypeSlot(slot = 1, type = NamedApiResource("electric", "https://pokeapi.co/api/v2/type/13/"))),
        )
    }
}
