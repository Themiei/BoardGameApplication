package com.nyp.scaffoldingapp.ui.pages.market

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.data.model.market.*

@Composable
fun MarketListingsScreen(
    onListingClick: (Int) -> Unit,
    viewModel: MarketOverviewViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MarketListingsContent(state, onListingClick, viewModel::loadListings)
}

@Composable
fun MarketListingsContent(
    state: MarketOverviewUiState,
    onListingClick: (Int) -> Unit,
    onRetry: () -> Unit
) {
    when (state) {
        is MarketListingsUiState.Loading -> CircularProgressIndicator()

        is MarketListingsUiState.Error -> Column {
            Text(state.message)
            Button(onClick = onRetry) { Text("Retry") }
        }

        is MarketListingsUiState.Success -> LazyColumn {
            items(state.listings, key = { it.id }) { listing ->
                ListingCard(listing, onClick = { onListingClick(listing.id) })
            }
        }
    }
}

@Composable
fun ListingCard(listing: MarketListing, onClick: () -> Unit) {
    val info = listing.baseListingInfo.firstOrNull() ?: return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // TODO: thumbnail from info.thumbnailUrl
            Text(info.displayTitle, style = MaterialTheme.typography.titleMedium)
            Text("$%.2f".format(info.price))
            Text("${info.condition} · ${info.seller}")
            Text(info.status.name)
        }
    }
}