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
import com.nyp.scaffoldingapp.data.model.collections.CollectionData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CollectionDetailViewModel private constructor(
    private val repo: CollectionRepository,
    private val collectionId: Int
) : ViewModel() {

    val state: StateFlow<CollectionDetailState> =
        repo.data.map(::buildState)
            .stateIn(viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                buildState(repo.data.value))

    private val _lastRemoved = MutableStateFlow<GameRef?>(null)
    val lastRemoved : StateFlow<GameRef?> = _lastRemoved.asStateFlow()

    fun removeGame(game : GameRef){
        repo.removeGameFromCollection(game.id, collectionId)
        _lastRemoved.value = game
    }

    fun undoRemove(){
        val game = _lastRemoved.value ?: return
        repo.addGameToCollection(game, collectionId)
        clearLastRemoved()
    }

    fun clearLastRemoved(){
        _lastRemoved.update{null}
    }
    companion object {
        fun factory(collectionId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as BoardGameApp
                CollectionDetailViewModel(app.collectionRepository, collectionId)
            }
        }
    }

    private fun buildState(snapshot: CollectionData): CollectionDetailState {

        val collection = snapshot.collections.find { it.id == collectionId }
            ?: return CollectionDetailState.NotFound

        val rows = snapshot.memberships
            .filter { it.collectionId == collectionId }
            .mapNotNull { m ->
                val game = snapshot.games.find {
                    it.id == m.gameId
                } ?: return@mapNotNull null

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

        return CollectionDetailState.Content(collection, rows)
    }

}

data class GameRowData(val game : GameRef, val dateAdded : Long, val playCount : Int)

sealed interface CollectionDetailState {
    data class Content(val collection: GameCollection, val games: List<GameRowData>) : CollectionDetailState
    data object NotFound : CollectionDetailState
}



