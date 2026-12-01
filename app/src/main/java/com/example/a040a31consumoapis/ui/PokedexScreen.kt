package com.example.a040a31consumoapis.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.a040a31consumoapis.R
import com.example.a040a31consumoapis.domain.PokemonSummary

/**
 * Pokédex index: one row per Pokémon, fetching the next page when the footer shows up.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokedexScreen(
    state: PokedexUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onPokemonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pokedex_title)) },
                actions = {
                    TextButton(onClick = onRefresh, enabled = !state.isRefreshing) {
                        Text(stringResource(R.string.pokedex_refresh))
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                state.items.isEmpty() && state.isRefreshing -> LoadingPane(stringResource(R.string.pokedex_loading))
                state.items.isEmpty() && state.error != null ->
                    ErrorPane(state.error, onRetry = onRefresh)
                else -> PokemonList(state = state, onLoadMore = onLoadMore, onPokemonClick = onPokemonClick)
            }
        }
    }
}

@Composable
private fun PokemonList(
    state: PokedexUiState,
    onLoadMore: () -> Unit,
    onPokemonClick: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
    ) {
        items(items = state.items, key = { summary -> summary.id }) { summary ->
            PokemonRow(summary = summary, onClick = { onPokemonClick(summary.name) })
        }

        item(key = "footer") {
            when {
                state.isLoadingMore -> Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }

                state.hasMore && state.error == null -> Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // The footer only composes when the list is nearly over: that is the
                    // "scroll reached the end" signal, so no scroll listener is needed.
                    LaunchedEffect(state.items.size) { onLoadMore() }
                    TextButton(onClick = onLoadMore) { Text(stringResource(R.string.pokedex_load_more)) }
                }

                else -> Text(
                    text = stringResource(
                        if (state.error != null) R.string.error_unknown else R.string.pokedex_end,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PokemonRow(summary: PokemonSummary, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = summary.spriteUrl,
                contentDescription = stringResource(R.string.sprite_of, summary.displayName),
                modifier = Modifier.size(56.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = summary.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = summary.number,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun LoadingPane(message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun ErrorPane(error: PokedexError, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = errorText(error),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onRetry) { Text(stringResource(R.string.pokedex_retry)) }
    }
}

/** Single place where a [PokedexError] becomes user-facing copy. */
@Composable
internal fun errorText(error: PokedexError): String = stringResource(
    when (error) {
        PokedexError.OFFLINE -> R.string.error_offline
        PokedexError.HTTP -> R.string.error_http
        PokedexError.UNKNOWN -> R.string.error_unknown
    },
)

/** Coloured label for a Pokémon type, with a neutral fallback for types added later. */
@Composable
internal fun TypeChip(type: String) {
    Box(
        modifier = Modifier
            .background(color = typeColor(type), shape = RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = typeLabel(type),
            style = MaterialTheme.typography.labelMedium,
            color = androidx.compose.ui.graphics.Color.White,
        )
    }
}
