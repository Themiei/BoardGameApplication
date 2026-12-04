package com.nyp.scaffoldingapp.ui.pages.collections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.data.CollectionRepository
import com.nyp.scaffoldingapp.data.model.collections.PlayError


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogPlayScreen(gameId : Int, onDone : () -> Unit, modifier: Modifier = Modifier){
    val viewModel: LogPlayViewModel = viewModel(factory = LogPlayViewModel.factory(gameId))
    val form by viewModel.form.collectAsState()

    LaunchedEffect(form.saved) { if (form.saved) onDone() }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Log a play") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        //form: main things use outline text fields
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = form.durationText,
                onValueChange = viewModel::onDurationChanged,
                label = { Text("Duration") },
                suffix = { Text("min") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = form.durationError != null,
                supportingText = { form.durationError?.let { Text(playErrorMessage(it)) } },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Players", style = MaterialTheme.typography.titleMedium)
            form.players.forEachIndexed { index, name ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { viewModel.onPlayerChanged(index, it) },
                        label = { Text("Player ${index + 1}") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (form.players.size > 1) {
                        IconButton(onClick = { viewModel.removePlayer(index) }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove player ${index + 1}"
                            )
                        }
                    }
                }
            }

            form.playersError?.let { ErrorText(playErrorMessage(it)) }
            TextButton(onClick = viewModel::addPlayer) { Text("Add player") }

            Text("Winner", style = MaterialTheme.typography.titleMedium)
            val options = listOf<String?>(null) + form.players.map {
                it.trim()
            }.filter {
                it.isNotEmpty()
            }.distinct()

            options.forEach { option ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable
                    {
                        viewModel.onWinnerChanged(option)
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = form.winner == option,
                        onClick = { viewModel.onWinnerChanged(option) })
                    Text(option ?: "No winner")
                }
            }

            form.winnerError?.let { ErrorText(playErrorMessage(it)) }
            form.formError?.let { ErrorText(playErrorMessage(it)) }

            Button(
                onClick = viewModel::save,
                enabled = form.canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save play")
            }

        }
    }

}

@Composable
private fun ErrorText(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

private fun playErrorMessage(error: PlayError): String = when (error) {
    PlayError.GAME_NOT_FOUND      -> "This game no longer exists"
    PlayError.NO_PLAYERS          -> "Add at least one player"
    PlayError.BLANK_NAME          -> "Player names cannot be empty"
    PlayError.DUPLICATE_NAME      -> "Two players have the same name"
    PlayError.WINNER_NOT_A_PLAYER -> "The winner must be one of the players"
    PlayError.DURATION_TOO_SHORT  -> "Must be at least 1 minute"
    PlayError.DURATION_TOO_LONG   -> "Must be at most ${CollectionRepository.MAX_PLAY_MINUTES} minutes"
    PlayError.DATE_IN_FUTURE      -> "The date cannot be in the future"
}