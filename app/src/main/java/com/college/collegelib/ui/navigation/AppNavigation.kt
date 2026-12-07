package com.college.collegelib.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.college.collegelib.ui.search.SearchScreen
import kotlinx.serialization.Serializable
import com.college.collegelib.ui.details.DetailsScreen
import com.college.collegelib.ui.saved.SavedScreen

@Serializable
object SearchRoute

@Serializable
data class DetailsRoute(val bookId: String)

@Serializable
object SavedRoute

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = SearchRoute,
        modifier = modifier
    ) {
        composable<SearchRoute> {
            SearchScreen(
                onBookClick = { id -> navController.navigate(DetailsRoute(id)) },
                onOpenSaved = { navController.navigate(SavedRoute) }
            )
        }
        composable<DetailsRoute> {
            DetailsScreen(onBack = { navController.popBackStack() })
        }
        composable<SavedRoute> {
            SavedScreen(
                onBack = { navController.popBackStack() },
                onBookClick = { id -> navController.navigate(DetailsRoute(id)) }
            )
        }
    }
}