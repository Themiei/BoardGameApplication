package com.nyp.scaffoldingapp.ui.pages.overview

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.UserApi
import com.nyp.scaffoldingapp.data.model.overview.GameListing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface OverviewGamesUiState {
    data object Loading : OverviewGamesUiState
    data class Success(val games: List<GameListing>) : OverviewGamesUiState
    data class Error(val message: String) : OverviewGamesUiState
}

class OverviewGamesViewModel : ViewModel() {
    private val _uiState =
        MutableStateFlow<OverviewGamesUiState>(OverviewGamesUiState.Loading)
    val uiState: StateFlow<OverviewGamesUiState> = _uiState.asStateFlow()

    init {
        loadGames()
    }

    fun loadGames() {
        viewModelScope.launch {
            _uiState.value = OverviewGamesUiState.Loading
            try {
                _uiState.value = OverviewGamesUiState.Success(UserApi.loadGameList())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("OverviewGames", "Load failed", e)
                _uiState.value = OverviewGamesUiState.Error("Couldn't load games overview: Please check your connection")
            }
        }
    }
}