package com.nyp.scaffoldingapp.ui.pages.market

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun MarketNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "listings",
        // Opening: both screens move left, so details come from the right
        enterTransition = { slideIntoContainer(SlideDirection.Left, tween(300)) },
        exitTransition = { slideOutOfContainer(SlideDirection.Left, tween(300)) },
        // Going back: both screens move right
        popEnterTransition = { slideIntoContainer(SlideDirection.Right, tween(300)) },
        popExitTransition = { slideOutOfContainer(SlideDirection.Right, tween(300)) }
    ) {
        composable("listings") {
            MarketListingsScreen(
                onListingClick = { id ->
                    navController.navigate("listing/$id") { launchSingleTop = true }
                }
            )
        }

        composable(
            route = "listing/{listingId}",
            arguments = listOf(navArgument("listingId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("listingId")

            MarketListingDetailsScreen(
                onBack = { navController.popBackStack() },
                onContactSeller = {
                    navController.navigate("contact/$id") { launchSingleTop = true }
                }
            )
        }

        composable(
            route = "contact/{listingId}",
            arguments = listOf(navArgument("listingId") { type = NavType.IntType })
        ) {
            MarketContactSellerScreen(onBack = { navController.popBackStack() })
        }
    }
}