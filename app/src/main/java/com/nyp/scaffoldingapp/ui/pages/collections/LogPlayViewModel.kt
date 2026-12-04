package com.nyp.scaffoldingapp.ui.pages.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nyp.scaffoldingapp.BoardGameApp
import com.nyp.scaffoldingapp.data.CollectionRepository
import com.nyp.scaffoldingapp.data.model.collections.PlayError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LogPlayViewModel private constructor (
    private val repo : CollectionRepository,
    private val gameId : Int
) : ViewModel(){
    private val _form = MutableStateFlow(LogPlayForm())
    val form : StateFlow<LogPlayForm> = _form.asStateFlow()

    fun onDurationChanged(text : String){
        val digits = text.filter{it.isDigit()}.take(4)
        _form.update{
            it.copy(
                durationText = digits, durationError = repo.validateDuration(digits.toIntOrNull() ?: 0)
            )
        }
    }
    fun onPlayerChanged(index: Int, name: String) =
        updatePlayers(_form.value.players.toMutableList().also { it[index] = name })

    fun addPlayer() = updatePlayers(_form.value.players + "")

    fun removePlayer(index: Int) =
        updatePlayers(_form.value.players.filterIndexed { i, _ -> i != index })

    fun onWinnerChanged(winner: String?) {
        _form.update { it.copy(winner = winner, winnerError = repo.validateWinner(winner, it.players)) }
    }

    private fun updatePlayers(players: List<String>) {
        _form.update { current ->
            val winner = current.winner?.takeIf { it -> players.any { it.trim().equals(it, ignoreCase = true) } }
            current.copy(
                players = players,
                winner = winner,
                playersError = repo.validatePlayers(players),
                winnerError = repo.validateWinner(winner, players)
            )
        }
    }

    fun save() {
        val f = _form.value
        val error = repo.logPlay(gameId, System.currentTimeMillis(), f.durationText.toIntOrNull() ?: 0, f.players, f.winner)
        _form.update {
            when (error) {
                null -> it.copy(saved = true)
                PlayError.DURATION_TOO_SHORT,
                PlayError.DURATION_TOO_LONG -> it.copy(durationError = error)

                PlayError.NO_PLAYERS,
                PlayError.BLANK_NAME,
                PlayError.DUPLICATE_NAME -> it.copy(playersError = error)

                PlayError.WINNER_NOT_A_PLAYER -> it.copy(winnerError = error)
                else -> it.copy(formError = error)
            }
        }
    }

    companion object {
        fun factory(gameId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as BoardGameApp
                LogPlayViewModel(app.collectionRepository, gameId)
            }
        }
    }
}

data class LogPlayForm(val durationText: String = "",
                       val players: List<String> = listOf(""),
                       val winner: String? = null,
                       val durationError: PlayError? = null,
                       val playersError: PlayError? = null,
                       val winnerError: PlayError? = null,
                       val formError: PlayError? = null,
                       val saved: Boolean = false){

    val canSave: Boolean
        get() = durationText.isNotBlank() && players.all { it.isNotBlank() } &&
                durationError == null && playersError == null && winnerError == null
}