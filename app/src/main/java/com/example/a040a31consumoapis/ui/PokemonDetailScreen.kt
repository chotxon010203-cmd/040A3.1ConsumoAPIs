package com.example.a040a31consumoapis.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.a040a31consumoapis.R
import com.example.a040a31consumoapis.domain.Pokemon
import com.example.a040a31consumoapis.domain.PokemonStat
import com.example.a040a31consumoapis.domain.toDisplayName

/** Full record of one Pokémon: artwork, types, measurements, base stats and abilities. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    state: PokemonDetailState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(state.pokemon?.displayName ?: state.name.toDisplayName()) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text(stringResource(R.string.pokedex_back)) }
                },
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            val pokemon = state.pokemon
            when {
                pokemon != null -> DetailContent(pokemon)
                state.isLoading -> LoadingPane(stringResource(R.string.detail_loading))
                state.error != null -> ErrorPane(error = state.error, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun DetailContent(pokemon: Pokemon) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        AsyncImage(
            model = pokemon.spriteUrl,
            contentDescription = stringResource(R.string.sprite_of, pokemon.displayName),
            modifier = Modifier.fillMaxWidth().height(200.dp),
        )

        Text(
            text = pokemon.number,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            pokemon.types.forEach { type ->
                TypeChip(type = type)
                Spacer(modifier = Modifier.size(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Fact(label = stringResource(R.string.detail_height), value = stringResource(R.string.detail_height_value, pokemon.heightMetres))
            Fact(label = stringResource(R.string.detail_weight), value = stringResource(R.string.detail_weight_value, pokemon.weightKilograms))
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        SectionTitle(stringResource(R.string.detail_stats))
        pokemon.stats.forEach { stat -> StatBar(stat) }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        SectionTitle(stringResource(R.string.detail_abilities))
        pokemon.abilities.forEach { ability ->
            val label = if (ability.isHidden) {
                stringResource(R.string.detail_ability_hidden, ability.displayName)
            } else {
                ability.displayName
            }
            Text(
                text = "• $label",
                modifier = Modifier.padding(vertical = 2.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(bottom = 8.dp),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun StatBar(stat: PokemonStat) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = statLabel(stat.name), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stat.baseValue.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        LinearProgressIndicator(
            progress = { stat.progress },
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        )
    }
}
