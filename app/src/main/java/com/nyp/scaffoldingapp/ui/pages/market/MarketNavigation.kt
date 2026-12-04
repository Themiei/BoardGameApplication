package com.nyp.scaffoldingapp.ui.pages.market

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nyp.scaffoldingapp.data.model.market.*

@Composable
fun MarketNavHost(navController: NavHostController) {
    // Created outside the NavHost so both screens share the loaded data
    val viewModel: MarketListingsViewModel = viewModel()

    NavHost(navController = navController, startDestination = "listings") {

        composable("listings") {
            MarketListingsScreen(
                onListingClick = { id ->
                    navController.navigate("listing/$id") { launchSingleTop = true }
                },
                viewModel = viewModel
            )
        }

        composable(
            route = "listing/{listingId}",
            arguments = listOf(navArgument("listingId") { type = NavType.IntType }),
            enterTransition = {
                slideIntoContainer(SlideDirection.Left, tween(300))
            },
            popExitTransition = {
                slideOutOfContainer(SlideDirection.Right, tween(300))
            }
        ) { entry ->
            val id = entry.arguments?.getInt("listingId")
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val listing = (state as? MarketListingsUiState.Success)
                ?.listings?.firstOrNull { it.id == id }

            MarketDetailScreen(listing, onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun MarketDetailScreen(listing: MarketListing?, onBack: () -> Unit) {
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