package com.nyp.scaffoldingapp.ui.pages.collections


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionDetailScreen(collectionId: Int, onBack: () -> Unit, onOpenGame: (Int) -> Unit, modifier: Modifier = Modifier) {
    val viewModel: CollectionDetailViewModel =
        viewModel(factory = CollectionDetailViewModel.factory(collectionId))
    val state by viewModel.state.collectAsState()

    val title = when (val current = state) {
        is CollectionDetailState.Content -> current.collection.name
        CollectionDetailState.NotFound -> "Collection"
    }

    val snackbarHost = remember { SnackbarHostState() }

    val lastRemoved by viewModel.lastRemoved.collectAsState()

    //coroutine to remove and undo the remove
    LaunchedEffect(lastRemoved) {
        val game = lastRemoved ?: return@LaunchedEffect
        val result = snackbarHost.showSnackbar(
            message = "Removed ${game.name}",
            actionLabel = "Undo",
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed)
            viewModel.undoRemove()
        else
            viewModel.clearLastRemoved()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        when (val current = state) {
            //NotFound page
            is CollectionDetailState.NotFound -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("This Collection does not exist")
                Button(onClick = onBack) { Text("Back") }
            }

            //CollectionData Loaded Screen
            is CollectionDetailState.Content ->
                //Handle case if collection data is empty
                if (current.games.isEmpty()) {
                    val colName = current.collection.name

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No games in $colName yet")
                    }
                } else {
                    //If collection isn't empty
                    LazyColumn(modifier = Modifier.padding(padding)) {
                        items(current.games, key = { it.game.id }) { row ->

                            val dismissState = rememberSwipeToDismissBoxState()
                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                onDismiss = { viewModel.removeGame(row.game) },
                                backgroundContent = {
                                    Box(
                                        Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.errorContainer)
                                            .padding(horizontal = 24.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            Icons.Default.Delete, contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }, modifier = Modifier.animateItem()
                            ) {
                                GameRow(
                                    name = row.game.name,
                                    thumbnailUrl = row.game.thumbnailURL,
                                    subtitle = gameRowSubtitle(row),
                                    onClick = { onOpenGame(row.game.id) }
                                )
                            }

                        }
                    }
                }
        }
    }
}

