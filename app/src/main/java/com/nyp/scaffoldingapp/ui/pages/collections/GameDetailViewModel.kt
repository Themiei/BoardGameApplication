package com.nyp.scaffoldingapp.ui.pages.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nyp.scaffoldingapp.BoardGameApp
import com.nyp.scaffoldingapp.data.CollectionRepository
import com.nyp.scaffoldingapp.data.model.collections.CollectionData
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.nyp.scaffoldingapp.data.collectionsContaining
import com.nyp.scaffoldingapp.data.model.collections.GameCollection
import com.nyp.scaffoldingapp.data.model.collections.GameRef
import com.nyp.scaffoldingapp.data.model.collections.PlaySession

class GameDetailViewModel private constructor(
    private val repo: CollectionRepository,
    private val gameId : Int) : ViewModel(){

    val state: StateFlow<GameDetailState> =
        repo.data.map(::buildState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), buildState(repo.data.value))



    fun setInCollection(collectionId: Int, include: Boolean) {
        val game = (state.value as? GameDetailState.Content)?.game ?: return
        if (include) repo.addGameToCollection(game, collectionId)
        else repo.removeGameFromCollection(game.id, collectionId)
    }

    private fun buildState(snapshot: CollectionData): GameDetailState {
        val game = snapshot.games.find { it.id == gameId }
            ?: return GameDetailState.NotFound

        val plays = snapshot.playSessions
            .filter { it.gameId == gameId }
            .sortedByDescending { it.datePlayed }

        val collections = snapshot.collectionsContaining(gameId)
        val allCollections = snapshot.collections.sortedBy { it.type }

        return GameDetailState.Content(game, plays, collections, allCollections)
    }

    companion object {
        fun factory(gameId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as BoardGameApp
                GameDetailViewModel(app.collectionRepository, gameId)
            }
        }
    }
}

sealed interface GameDetailState {
    data class Content(
        val game: GameRef,
        val plays: List<PlaySession>,
        val collections: List<GameCollection>,
        val allCollections: List<GameCollection>
    ) : GameDetailState
    data object NotFound : GameDetailState
}