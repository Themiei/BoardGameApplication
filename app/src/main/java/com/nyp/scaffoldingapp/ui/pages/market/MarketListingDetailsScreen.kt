package com.nyp.scaffoldingapp.ui.pages.market

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MarketListingDetailsScreen(
    onBack: () -> Unit,
    viewModel: MarketListingDetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            TextButton(onClick = onBack) { Text("Back") }

            when (val state = uiState) {
                is MarketListingDetailsUiState.Loading -> CircularProgressIndicator()

                is MarketListingDetailsUiState.Error -> {
                    Text(state.message)
                    Button(onClick = viewModel::loadListing) { Text("Retry") }
                }

                is MarketListingDetailsUiState.Success -> {
                    val info = state.listing.baseListingInfo.firstOrNull()
                    val details = state.listing.detailedListingInfo.firstOrNull()

                    if (info == null) {
                        Text("Listing not available")
                    } else {
                        Text(info.displayTitle, style = MaterialTheme.typography.headlineSmall)
                        Text("$%.2f".format(info.price))
                        Text("Condition: ${info.condition.name.replace("_", " ")}")
                        Text("Seller: ${info.seller}")
                        Text("Status: ${info.status.name}")
                        details?.let {
                            Spacer(Modifier.height(16.dp))
                            Text(it.description)
                            Text("Meetup: ${it.meetupLocation}")
                            Text("Payment: ${it.payment.name}")
                            Text(
                                "Listed on: " +
                                        SimpleDateFormat("d MMM yyyy", Locale.getDefault())
                                            .format(Date(it.dateAdded))
                            )
                        }
                    }
                }
            }
        }
    }
}