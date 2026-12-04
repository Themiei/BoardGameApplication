package com.nyp.scaffoldingapp.ui.pages.market

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun MarketNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "listings",
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        // The grid
        composable("listings") {
            MarketListingsScreen(
                onListingClick = { id ->
                    navController.navigate("listing/$id") { launchSingleTop = true }
                }
            )
        }

        // The details of one listing
        composable(
            route = "listing/{listingId}",
            arguments = listOf(navArgument("listingId") { type = NavType.IntType })
        ) {
            MarketListingDetailsScreen(onBack = { navController.popBackStack() })
        }
    }
}