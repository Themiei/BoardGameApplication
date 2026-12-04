package com.nyp.scaffoldingapp.ui.pages.market

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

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

            MarketListingDetailsScreen(listing, onBack = { navController.popBackStack() })
        }
    }
}