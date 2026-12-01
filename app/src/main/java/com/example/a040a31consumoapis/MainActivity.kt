package com.example.a040a31consumoapis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a040a31consumoapis.ui.PokedexScreen
import com.example.a040a31consumoapis.ui.PokedexViewModel
import com.example.a040a31consumoapis.ui.PokemonDetailScreen
import com.example.a040a31consumoapis.ui.theme._040A31ConsumoAPIsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _040A31ConsumoAPIsTheme {
                PokedexApp()
            }
        }
    }
}

/**
 * Two screens, one back stack: the list and the detail of the Pokémon the user opened.
 * System back closes the detail instead of leaving the app.
 */
@Composable
private fun PokedexApp(viewModel: PokedexViewModel = viewModel(factory = PokedexViewModel.Factory)) {
    val state by viewModel.state.collectAsState()
    val detail = state.detail

    BackHandler(enabled = detail != null) { viewModel.closeDetail() }

    if (detail == null) {
        PokedexScreen(
            state = state,
            onRefresh = viewModel::refresh,
            onLoadMore = viewModel::loadMore,
            onPokemonClick = viewModel::openDetail,
        )
    } else {
        PokemonDetailScreen(
            state = detail,
            onBack = viewModel::closeDetail,
            onRetry = viewModel::retryDetail,
        )
    }
}
