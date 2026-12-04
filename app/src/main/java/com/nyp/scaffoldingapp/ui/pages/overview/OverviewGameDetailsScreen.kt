package com.nyp.scaffoldingapp.ui.pages.overview

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun OverviewGameDetailsScreen(
    onBack: () -> Unit,
    viewModel: OverviewGameDetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            TextButton(onClick = onBack) { Text("Close") }

            when (val state = uiState) {
                is GameDetailsUiState.Loading -> CircularProgressIndicator()

                is GameDetailsUiState.Error -> {
                    Text(state.message)
                    Button(onClick = viewModel::loadGame) { Text("Retry") }
                }

                is GameDetailsUiState.Success -> {
                    state.game.baseInformation.firstOrNull()?.let {
                        Text(it.name, style = MaterialTheme.typography.headlineSmall)
                    }
                    state.game.detailedInformation.firstOrNull()?.let {
                        Text(it.subtitle, style = MaterialTheme.typography.titleMedium)
                        Text("Rating: ${it.rating} (${it.reviewCount} reviews)")
                        Text("Trending rank: #${it.trendingRank}")
                        Spacer(Modifier.height(16.dp))
                        Text("Type: ${it.type.name}")
                        Text("Categories: ${it.categories.joinToString()}")
                        Text("Creator: ${it.creator}")
                        Text("Artist: ${it.artist}")
                        Text("Publisher: ${it.publisher}")
                        Text("Players: ${it.players}")
                        Text("Playing time: ${it.playingTime}")
                        Text("Age: ${it.age}+")
                        Text("Weight: ${it.weight}")
                        Text("Retail price: $%.2f".format(it.retailPrice))
                        Spacer(Modifier.height(16.dp))
                        Text(it.description)
                    }
                }
            }
        }
    }
}