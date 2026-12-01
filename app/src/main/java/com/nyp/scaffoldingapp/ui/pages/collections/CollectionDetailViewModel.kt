package com.nyp.scaffoldingapp.ui.pages.collections


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nyp.scaffoldingapp.BoardGameApp
import com.nyp.scaffoldingapp.data.CollectionRepository
import com.nyp.scaffoldingapp.data.model.collections.GameCollection
import com.nyp.scaffoldingapp.data.model.collections.GameRef
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CollectionDetailViewModel private constructor(
    private val repo: CollectionRepository,
    private val collectionId: Int
) : ViewModel() {

    val state: StateFlow<CollectionDetailState> = repo.data.map { snapshot ->
        val collection = snapshot.collection.find { it.id == collectionId }
            ?: return@map CollectionDetailState.NotFound

        val rows = snapshot.membership
            .filter { it.collectionID == collectionId }
            .mapNotNull { m ->
                val game = snapshot.games.find{
                    it.id == m.gameID
                } ?:
                return@mapNotNull null

                GameRowData(
                    game = game,
                    dateAdded = m.dateAdded,
                    playCount = snapshot.playSessions.count
                    {
                        it.gameId == game.id
                    }
                )
            }
            .sortedByDescending { it.dateAdded }

        CollectionDetailState.Content(collection, rows)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CollectionDetailState.NotFound)

    companion object {
        fun factory(collectionId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as BoardGameApp
                CollectionDetailViewModel(app.collectionRepository, collectionId)
            }
        }
    }

}

data class GameRowData(val game : GameRef, val dateAdded : Long, val playCount : Int)

sealed interface CollectionDetailState {
    data class Content(val collection: GameCollection, val games: List<GameRowData>) : CollectionDetailState
    data object NotFound : CollectionDetailState
}

