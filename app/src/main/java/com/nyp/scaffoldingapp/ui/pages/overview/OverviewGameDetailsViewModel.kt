package com.nyp.scaffoldingapp.ui.pages.overview

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.UserApi
import com.nyp.scaffoldingapp.data.model.overview.GameListing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface GameDetailsUiState {
    data object Loading : GameDetailsUiState
    data class Success(val game: GameListing) : GameDetailsUiState
    data class Error(val message: String) : GameDetailsUiState
}

class OverviewGameDetailsViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val gameId: Int = checkNotNull(savedStateHandle["gameId"])

    private val _uiState = MutableStateFlow<GameDetailsUiState>(GameDetailsUiState.Loading)
    val uiState: StateFlow<GameDetailsUiState> = _uiState.asStateFlow()

    init {
        loadGame()
    }

    fun loadGame() {
        viewModelScope.launch {
            _uiState.value = GameDetailsUiState.Loading
            try {
                val game = UserApi.loadGameList().firstOrNull { it.id == gameId }
                _uiState.value =
                    if (game != null) GameDetailsUiState.Success(game)
                    else GameDetailsUiState.Error("Game not available")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GameDetails", "Load failed", e)
                _uiState.value = GameDetailsUiState.Error("Couldn't load game details: Please check your connection")
            }
        }
    }
}