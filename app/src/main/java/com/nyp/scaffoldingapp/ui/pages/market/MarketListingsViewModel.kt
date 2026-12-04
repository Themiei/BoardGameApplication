package com.nyp.scaffoldingapp.ui.pages.market

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.nyp.scaffoldingapp.data.model.market.*
import com.nyp.scaffoldingapp.UserApi

sealed interface MarketListingsUiState {
    data object Loading : MarketListingsUiState
    data class Success(val listings: List<MarketListing>) : MarketListingsUiState
    data class Error(val message: String) : MarketListingsUiState
}

class MarketListingsViewModel : ViewModel() {
    private val _uiState =
        MutableStateFlow<MarketListingsUiState>(MarketListingsUiState.Loading)
    val uiState: StateFlow<MarketListingsUiState> = _uiState.asStateFlow()

    init {
        loadListings()
    }

    fun loadListings() {
        viewModelScope.launch {
            _uiState.value = MarketListingsUiState.Loading
            try {
                _uiState.value =
                    MarketListingsUiState.Success(UserApi.loadMarketData())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MarketListings", "Load failed", e)
                _uiState.value = MarketListingsUiState.Error("Couldn't load listings: Please check your connection")
            }
        }
    }
}