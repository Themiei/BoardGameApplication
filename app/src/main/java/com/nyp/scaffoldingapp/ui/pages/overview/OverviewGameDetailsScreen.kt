package com.nyp.scaffoldingapp.ui.pages.overview

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@Composable
fun OverviewGameDetailsScreen(
    onBack: () -> Unit,
    viewModel: OverviewGameDetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize()) {
        Box {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (val state = uiState) {
                    is GameDetailsUiState.Loading ->
                        CircularProgressIndicator(Modifier.padding(16.dp, 64.dp))

                    is GameDetailsUiState.Error ->
                        Column(Modifier.padding(16.dp, 64.dp)) {
                            Text(state.message)
                            Button(onClick = viewModel::loadGame) { Text("Retry") }
                        }

                    is GameDetailsUiState.Success -> {
                        val base = state.game.baseInformation.firstOrNull()

                        AsyncImage(
                            model = base?.thumbnailUrl,
                            contentDescription = base?.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                        )
                        Column(Modifier.padding(16.dp)) {
                            base?.let {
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

            FilledTonalButton(onClick = onBack, modifier = Modifier.padding(8.dp)) {
                Text("Close")
            }
        }
    }
}