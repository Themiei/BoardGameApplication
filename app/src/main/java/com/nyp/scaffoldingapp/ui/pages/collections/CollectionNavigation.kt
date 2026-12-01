package com.nyp.scaffoldingapp.ui.pages.collections

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument


object CollectionsRoutes {
    const val OVERVIEW = "collections"
    const val DETAIL = "collection/{collectionId}"
    const val ARG_COLLECTION_ID = "collectionId"

    fun detail(collectionId: Int) = "collection/$collectionId"
}

@Composable
fun CollectionsNavHost(navController: NavHostController) {

    NavHost(

        navController = navController,
        startDestination = CollectionsRoutes.OVERVIEW

    ) {

        composable(CollectionsRoutes.OVERVIEW) {
            CollectionsScreen(
                onOpenCollection = { id -> navController.navigate(CollectionsRoutes.detail(id)) }
            )
        }
        composable(
            route = CollectionsRoutes.DETAIL,
            arguments = listOf(navArgument(CollectionsRoutes.ARG_COLLECTION_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(CollectionsRoutes.ARG_COLLECTION_ID) ?: return@composable
            CollectionDetailPlaceholder(collectionId = id, onBack = { navController.popBackStack() })
        }
    }
}


