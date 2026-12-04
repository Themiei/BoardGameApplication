package com.nyp.scaffoldingapp.ui.pages.overview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.data.model.overview.GameListing

@Composable
fun OverviewGamesScreen(
    onGameClick: (Int) -> Unit = {},
    viewModel: OverviewGamesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is OverviewGamesUiState.Loading -> CircularProgressIndicator()

        is OverviewGamesUiState.Error -> Column {
            Text(state.message)
            Button(onClick = viewModel::loadGames) { Text("Retry") }
        }

        is OverviewGamesUiState.Success -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.games, key = { it.id }) { game ->
                GameCard(game, onClick = { onGameClick(game.id) })
            }
        }
    }
}
@Composable
fun GameCard(game: GameListing, onClick: () -> Unit) {
    val info = game.baseInformation.firstOrNull() ?: return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // TODO: thumbnail from info.thumbnailUrl
            Text(info.name, style = MaterialTheme.typography.titleMedium)
        }
    }
}
