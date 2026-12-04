package com.nyp.scaffoldingapp.ui.pages.collections

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nyp.scaffoldingapp.data.model.collections.GameCollection
import com.nyp.scaffoldingapp.data.model.collections.GameRef
import com.nyp.scaffoldingapp.data.model.collections.PlaySession
import kotlin.collections.getValue
import kotlin.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(gameId: Int, onBack: () -> Unit, onLogPlay: () -> Unit, modifier: Modifier = Modifier) {

    val viewModel: GameDetailViewModel = viewModel(factory = GameDetailViewModel.factory(gameId))
    val state by viewModel.state.collectAsState()

    var showSheet by rememberSaveable { mutableStateOf(false) }

    val title = when (val current = state) {
        is GameDetailState.NotFound -> "Game"
        is GameDetailState.Content -> current.game.name
    }

    val context = LocalContext.current

    Scaffold(
        modifier = modifier,
        topBar ={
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
    ) { padding ->
        when (val current = state) {
            //not found branch for when game does not have a list
            is GameDetailState.NotFound ->
                Column(){
                    Text("This game no longer exists")
                    Button(onClick = onBack) { Text("Back") }
                }

            //if the game is found
            is GameDetailState.Content -> {
                LazyColumn(
                    modifier = Modifier.padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            //async image call, uses coil3
                            AsyncImage(
                                model = current.game.thumbnailURL,
                                contentDescription = null,
                                placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
                                error = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(modifier = modifier) {
                                Text(
                                    text = inCollectionsText(current.collections),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,

                                    )
                                Button(onClick = onLogPlay) {
                                    Text("Log Play")
                                }
                                OutlinedButton(
                                    onClick =
                                        {
                                            showSheet = true
                                        }) {
                                    Text("Manage collections")
                                }
                            }
                        }

                    }
                    item {
                        Text("Play history", style = MaterialTheme.typography.titleMedium)
                    }

                    if (current.plays.isEmpty()) {
                        item { Text("No plays logged yet") }
                    } else {
                        items(current.plays, key = { it.id }) { play ->
                            Text(playSummary(play, context))
                        }
                    }
                }
                if (showSheet) {
                    //display button to add or remove from a collection
                    ModalBottomSheet(onDismissRequest =
                        {
                            showSheet = false
                        }) {
                        Text("Collections", style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
                        current.allCollections.forEach { collection ->
                            val checked = current.collections.any { it.id == collection.id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.setInCollection(collection.id, !checked) }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange =
                                    {
                                        viewModel.setInCollection(collection.id, it)
                                    })
                                Text(collection.name)
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

private fun inCollectionsText(collections: List<GameCollection>): String =
    if (collections.isEmpty())
        "Not in any collection"
    else
        "In: " + collections.joinToString { it.name }

private fun playSummary(play: PlaySession, context: Context): String {
    val date = DateUtils.formatDateTime(context, play.datePlayed, DateUtils.FORMAT_SHOW_DATE)
    val result = play.winner?.let { "$it won" } ?: "No winner"
    return "$date : ${play.durationMinutes} min : $result"
}