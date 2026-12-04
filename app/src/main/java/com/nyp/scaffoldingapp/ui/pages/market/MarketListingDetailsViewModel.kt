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

sealed interface MarketListingDetailsUiState {
    data object Loading : MarketListingDetailsUiState
    data class Success(val listing: MarketListing) : MarketListingDetailsUiState
    data class Error(val message: String) : MarketListingDetailsUiState
}

class MarketListingDetailsViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val listingId: Int = checkNotNull(savedStateHandle["listingId"])

    private val _uiState =
        MutableStateFlow<MarketListingDetailsUiState>(MarketListingDetailsUiState.Loading)
    val uiState: StateFlow<MarketListingDetailsUiState> = _uiState.asStateFlow()

    init {
        loadListing()
    }

    fun loadListing() {
        viewModelScope.launch {
            _uiState.value = MarketListingDetailsUiState.Loading
            try {
                val listing = UserApi.loadMarketData().firstOrNull { it.id == listingId }
                _uiState.value =
                    if (listing != null) MarketListingDetailsUiState.Success(listing)
                    else MarketListingDetailsUiState.Error("Listing not available")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MarketDetails", "Load failed", e)
                _uiState.value = MarketListingDetailsUiState.Error("Couldn't load listing: Please check your connection")
            }
        }
    }
}