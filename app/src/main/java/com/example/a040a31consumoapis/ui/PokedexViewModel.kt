package com.example.a040a31consumoapis.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a040a31consumoapis.data.PokemonRepository
import com.example.a040a31consumoapis.data.remote.PokeApiClient
import com.example.a040a31consumoapis.domain.Pokemon
import com.example.a040a31consumoapis.domain.PokemonSummary
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

/**
 * Everything the Pokédex screens draw.
 *
 * Errors travel as a [PokedexError] kind, not as text: the wording belongs to `strings.xml`
 * so the ViewModel stays free of Android resources and cheap to test.
 */
data class PokedexUiState(
    val items: List<PokemonSummary> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: PokedexError? = null,
    val detail: PokemonDetailState? = null,
)

/** The opened Pokémon, which can be loading, failed or resolved. */
data class PokemonDetailState(
    val name: String,
    val isLoading: Boolean = false,
    val error: PokedexError? = null,
    val pokemon: Pokemon? = null,
)

enum class PokedexError { OFFLINE, HTTP, UNKNOWN }

/**
 * Page bookkeeping and network calls for the Pokédex.
 *
 * Kept in a ViewModel so the list survives configuration changes (rotation) instead of being
 * refetched: [loadedPages] is the only mutable state outside [state].
 */
class PokedexViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _state = MutableStateFlow(PokedexUiState())
    val state: StateFlow<PokedexUiState> = _state.asStateFlow()

    private var loadedPages = 0

    init {
        refresh()
    }

    /** Reloads the first page; used on start, on retry and by the toolbar button. */
    fun refresh() {
        if (_state.value.isRefreshing) return
        loadedPages = 0
        _state.update { it.copy(isRefreshing = true, error = null) }
        viewModelScope.launch {
            try {
                val summaries = repository.loadSummaries(offset = 0)
                loadedPages = 1
                _state.update {
                    it.copy(
                        items = summaries,
                        isRefreshing = false,
                        hasMore = summaries.size >= PokemonRepository.PAGE_SIZE,
                        error = null,
                    )
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                _state.update { it.copy(isRefreshing = false, error = throwable.toPokedexError()) }
            }
        }
    }

    /** Appends the next page; guarded so a fast scroll cannot fire two requests at once. */
    fun loadMore() {
        val current = _state.value
        if (current.isRefreshing || current.isLoadingMore || !current.hasMore) return
        _state.update { it.copy(isLoadingMore = true, error = null) }
        viewModelScope.launch {
            try {
                val summaries = repository.loadSummaries(offset = loadedPages * PokemonRepository.PAGE_SIZE)
                loadedPages += 1
                _state.update { state ->
                    val knownIds = state.items.mapTo(HashSet()) { it.id }
                    state.copy(
                        items = state.items + summaries.filterNot { it.id in knownIds },
                        isLoadingMore = false,
                        hasMore = summaries.size >= PokemonRepository.PAGE_SIZE,
                    )
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                _state.update { it.copy(isLoadingMore = false, error = throwable.toPokedexError()) }
            }
        }
    }

    fun openDetail(name: String) {
        _state.update { it.copy(detail = PokemonDetailState(name = name, isLoading = true)) }
        viewModelScope.launch {
            try {
                val pokemon = repository.loadDetail(name)
                _state.update { state ->
                    if (state.detail?.name == name) {
                        state.copy(detail = PokemonDetailState(name = name, pokemon = pokemon))
                    } else {
                        state
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                _state.update { state ->
                    if (state.detail?.name == name) {
                        state.copy(detail = PokemonDetailState(name = name, error = throwable.toPokedexError()))
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun retryDetail() {
        _state.value.detail?.let { openDetail(it.name) }
    }

    fun closeDetail() {
        _state.update { it.copy(detail = null) }
    }

    companion object {
        /** Built by hand because the repository needs the Retrofit service, not a Context. */
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PokedexViewModel(PokemonRepository(PokeApiClient.service)) as T
        }
    }
}

private fun Throwable.toPokedexError(): PokedexError = when (this) {
    is IOException -> PokedexError.OFFLINE
    is HttpException -> PokedexError.HTTP
    else -> PokedexError.UNKNOWN
}
