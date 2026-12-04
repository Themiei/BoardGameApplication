package com.nyp.scaffoldingapp.ui.pages.overview

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun GamesNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "games") {

        composable(
            route = "games",
            // The list stays still underneath
            exitTransition = { ExitTransition.KeepUntilTransitionsFinished },
            popEnterTransition = { EnterTransition.None }
        ) {
            OverviewGamesScreen(
                onGameClick = { id ->
                    navController.navigate("game/$id") { launchSingleTop = true }
                }
            )
        }

        composable(
            route = "game/{gameId}",
            arguments = listOf(navArgument("gameId") { type = NavType.IntType }),
            enterTransition = { slideIntoContainer(SlideDirection.Up, tween(300)) },
            popExitTransition = { slideOutOfContainer(SlideDirection.Down, tween(300)) }
        ) {
            OverviewGameDetailsScreen(onBack = { navController.popBackStack() })
        }
    }
}