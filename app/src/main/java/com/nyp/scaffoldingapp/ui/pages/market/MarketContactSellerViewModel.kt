package com.nyp.scaffoldingapp.ui.pages.market

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.UserApi
import com.nyp.scaffoldingapp.data.model.market.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MarketContactSellerUiState {
    data object Loading : MarketContactSellerUiState
    data class Success(
        val listing: MarketListing,
        val messages: List<String> = emptyList()
    ) : MarketContactSellerUiState

    data class Error(val message: String) : MarketContactSellerUiState
}

class MarketContactSellerViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val listingId: Int =
        checkNotNull(savedStateHandle["listingId"])

    private val _uiState =
        MutableStateFlow<MarketContactSellerUiState>(
            MarketContactSellerUiState.Loading
        )

    val uiState: StateFlow<MarketContactSellerUiState> =
        _uiState.asStateFlow()

    init {
        loadChat()
    }

    fun loadChat() {
        viewModelScope.launch {
            _uiState.value = MarketContactSellerUiState.Loading

            try {
                val listing = UserApi.loadMarketData()
                    .firstOrNull { it.id == listingId }

                _uiState.value =
                    if (listing != null) {
                        MarketContactSellerUiState.Success(listing)
                    } else {
                        MarketContactSellerUiState.Error(
                            "Chat not available"
                        )
                    }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MarketContact", "Load failed", e)

                _uiState.value =
                    MarketContactSellerUiState.Error(
                        "Couldn't load chat: Please check your connection"
                    )
            }
        }
    }

    fun sendMessage(message: String) {
        if (message.isBlank()) return

        val currentState =
            _uiState.value as? MarketContactSellerUiState.Success ?: return

        _uiState.value = currentState.copy(
            messages = currentState.messages + message.trim()
        )
    }
}
