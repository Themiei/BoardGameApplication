package com.nyp.scaffoldingapp.ui.pages.market

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nyp.scaffoldingapp.data.model.market.*

@Composable
fun MarketListingsScreen(
    onListingClick: (Int) -> Unit = {},
    viewModel: MarketListingsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MarketListingsContent(state, onListingClick, viewModel::loadListings)
}

@Composable
fun MarketListingsContent(
    state: MarketListingsUiState,
    onListingClick: (Int) -> Unit,
    onRetry: () -> Unit
) {
    when (state) {
        is MarketListingsUiState.Loading -> CircularProgressIndicator()

        is MarketListingsUiState.Error -> Column {
            Text(state.message)
            Button(onClick = onRetry) { Text("Retry") }
        }

        is MarketListingsUiState.Success -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = info.thumbnailUrl,
            contentDescription = info.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                info.displayTitle,
                style = MaterialTheme.typography.titleMedium,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text("$%.2f".format(info.price))
            Text(
                "${info.condition.name.replace("_", " ")} · ${info.seller}",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(info.status.name)
        }
    }
}