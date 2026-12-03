package com.nyp.scaffoldingapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.data.model.collections.ErrorStatus

@Composable
fun LoadError(message: String,
                      onRetry: () -> Unit,
                      modifier: Modifier = Modifier) {
    Column(

        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

fun loadErrorMessage(reason: ErrorStatus): String = when (reason) {
    ErrorStatus.NO_CONNECTION -> "No connection. Check your network and try again."
    ErrorStatus.TIMEOUT -> "The server is taking too long. Try again."
    ErrorStatus.SERVER -> "The server had a problem. Try again later."
    ErrorStatus.BAD_DATA -> "Couldn't read your collection data."
    ErrorStatus.UNKNOWN -> "Something went wrong. Try again."
}