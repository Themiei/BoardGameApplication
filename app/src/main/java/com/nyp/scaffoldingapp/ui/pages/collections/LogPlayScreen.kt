package com.nyp.scaffoldingapp.ui.pages.collections

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun LogPlayScreen(gameId : Int, onDone : () -> Unit){
    Column(){
        Text("Log a play for game $gameId")
        Button(onClick = onDone) { Text("Back") }
    }
}