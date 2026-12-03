package com.college.collegelib.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.college.collegelib.ui.search.SearchScreen
import kotlinx.serialization.Serializable
import com.college.collegelib.ui.details.DetailsScreen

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
            Placeholder("Сохранённые книги")
        }
    }
}

@Composable
private fun Placeholder(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text)
    }
}