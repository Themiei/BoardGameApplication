package com.nyp.scaffoldingapp.ui.pages.collections


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.ui.components.GameRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionDetailScreen(collectionId: Int, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel: CollectionDetailViewModel = viewModel(factory = CollectionDetailViewModel.factory(collectionId))
    val state by viewModel.state.collectAsState()

    val title = when (val current = state) {
        is CollectionDetailState.Content -> current.collection.name
        CollectionDetailState.NotFound   -> "Collection"
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val current = state) {
            is CollectionDetailState.NotFound -> Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("This Collection does not exist")
                Button(onClick = onBack) { Text("Back") }
            }

            is CollectionDetailState.Content ->
                if (current.games.isEmpty()) {
                    val colName = current.collection.name

                    Column(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                ) {
                    Text("No games in $colName yet")
                }
            }  else {
                    LazyColumn(modifier = Modifier.padding(padding)) {
                        items(current.games, key = { it.game.id }) { row ->
                            GameRow(
                                name = row.game.name,
                                thumbnailUrl = row.game.thumbNailURL,
                                subtitle = gameRowSubtitle(row),
                                onClick = { },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
    }
}

