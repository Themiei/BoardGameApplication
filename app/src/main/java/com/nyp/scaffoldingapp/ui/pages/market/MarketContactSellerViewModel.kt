package com.nyp.scaffoldingapp.ui.pages.market

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MarketContactSellerUiState(
    val listingId: Int
)

class MarketContactSellerViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val listingId: Int = checkNotNull(savedStateHandle["listingId"])

    private val _uiState = MutableStateFlow(MarketContactSellerUiState(listingId))
    val uiState: StateFlow<MarketContactSellerUiState> = _uiState.asStateFlow()
}