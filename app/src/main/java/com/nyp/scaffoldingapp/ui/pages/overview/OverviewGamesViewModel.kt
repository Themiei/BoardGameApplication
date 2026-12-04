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
    data class Success(
        val games: List<GameListing>,
        val isTrending: Boolean = false
    ) : OverviewGamesUiState
    data class Error(val message: String) : OverviewGamesUiState
}

class OverviewGamesViewModel : ViewModel() {
    private val _uiState =
        MutableStateFlow<OverviewGamesUiState>(OverviewGamesUiState.Loading)
    val uiState: StateFlow<OverviewGamesUiState> = _uiState.asStateFlow()

    // Original order, kept so sorting can be turned off
    private var allGames: List<GameListing> = emptyList()

    init {
        loadGames()
    }

    fun loadGames() {
        viewModelScope.launch {
            _uiState.value = OverviewGamesUiState.Loading
            try {
                allGames = UserApi.loadGameList()
                _uiState.value = OverviewGamesUiState.Success(allGames)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("OverviewGames", "Load failed", e)
                _uiState.value = OverviewGamesUiState.Error("Couldn't load games")
            }
        }
    }

    fun toggleTrending() {
        val current = _uiState.value as? OverviewGamesUiState.Success ?: return
        val trending = !current.isTrending

        val games = if (trending) {
            // Rank 1 first; games without details go last
            allGames.sortedBy {
                it.detailedInformation.firstOrNull()?.trendingRank ?: Int.MAX_VALUE
            }
        } else {
            allGames
        }

        _uiState.value = OverviewGamesUiState.Success(games, trending)
    }

    fun surpriseMe(): Int? = allGames.randomOrNull()?.id
}

