package com.nyp.scaffoldingapp.ui.pages.market

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.data.model.market.*

@Composable
fun MarketListingDetailsScreen(listing: MarketListing?, onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            TextButton(onClick = onBack) { Text("Back") }

            val info = listing?.baseListingInfo?.firstOrNull()
            val details = listing?.detailedListingInfo?.firstOrNull()

            if (info == null) {
                Text("Listing not available")
            } else {
                Text(info.displayTitle, style = MaterialTheme.typography.headlineSmall)
                Text("$%.2f".format(info.price))
                Text("Condition: ${info.condition}")
                Text("Seller: ${info.seller}")
                Text("Status: ${info.status.name}")
                details?.let {
                    Spacer(Modifier.height(16.dp))
                    Text(it.description)
                    Text("Meetup: ${it.meetupLocation}")
                }
            }
        }
    }
}