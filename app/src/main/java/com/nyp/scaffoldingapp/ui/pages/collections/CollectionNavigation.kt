package com.nyp.scaffoldingapp.ui.pages.collections

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument


object CollectionsRoutes {
    //address for nav
    const val OVERVIEW = "collections"
    const val DETAIL = "collection/{collectionId}"
    const val ARG_COLLECTION_ID = "collectionId"
    const val GAME = "game/{gameId}"
    const val LOG_PLAY = "game/{gameId}/log"
    const val ARG_GAME_ID = "gameId"

    fun game(gameId: Int) = "game/$gameId"

    fun logPlay(gameId: Int) = "game/$gameId/log"

    fun detail(collectionId: Int) = "collection/$collectionId"
}

@Composable
fun CollectionsNavHost(navController: NavHostController) {

    NavHost(

        navController = navController,
        startDestination = CollectionsRoutes.OVERVIEW,


        ) {
        //registers intended composables into navgraph
        composable(CollectionsRoutes.OVERVIEW) {
            CollectionsScreen(
                onOpenCollection = { id -> navController.navigate(CollectionsRoutes.detail(id)) }
            )
        }
        composable(
            route = CollectionsRoutes.DETAIL,
            arguments = listOf(navArgument(CollectionsRoutes.ARG_COLLECTION_ID) {
                type = NavType.IntType
            })
        ) { entry ->
            val collectionId =
                entry.arguments?.getInt(CollectionsRoutes.ARG_COLLECTION_ID) ?: return@composable
            CollectionDetailScreen(
                collectionId = collectionId,
                onBack = { navController.popBackStack() },
                onOpenGame = { gameId -> navController.navigate(CollectionsRoutes.game(gameId)) }
            )
        }

        composable(
            route = CollectionsRoutes.GAME,
            arguments = listOf(navArgument(CollectionsRoutes.ARG_GAME_ID) {
                type = NavType.IntType
            })
        ) { entry ->
            val gameId = entry.arguments?.getInt(CollectionsRoutes.ARG_GAME_ID) ?: return@composable
            GameDetailScreen(
                gameId = gameId,
                onBack = { navController.popBackStack() },
                onLogPlay = { navController.navigate(CollectionsRoutes.logPlay(gameId)) }
            )
        }
        composable(
            route = CollectionsRoutes.LOG_PLAY,
            arguments = listOf(navArgument(CollectionsRoutes.ARG_GAME_ID) {
                type = NavType.IntType
            })
        ) { entry ->
            val gameId = entry.arguments?.getInt(CollectionsRoutes.ARG_GAME_ID) ?: return@composable
            LogPlayScreen(
                gameId = gameId,
                onDone = { navController.popBackStack() }
            )
        }
    }
}





