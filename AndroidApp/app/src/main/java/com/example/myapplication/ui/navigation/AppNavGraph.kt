package com.example.myapplication.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.ui.Modifier
import androidx.navigation.NamedNavArgument
import androidx.navigation.compose.NavHost

import com.example.myapplication.R

@Composable
fun AppNavHost (
    navController: NavController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = RootGraph.Home.route
    )
}


sealed class RootGraph(
    val route: String,
    val startingDestination: AppDestination.NavMenuDestination
) {
    data object Home        : RootGraph("home_graph", AppDestination.HomeDestination)
    data object ShowObjects : RootGraph("showObjects_graph", AppDestination.ShowObjectsDestination)
}


//TODO Anpassen
object RouteArgs {const val BOOK_ID = "id"}

//

sealed class AppDestination(
    val route: String,
    @StringRes val titleRes: Int,
    val arguments: List<NamedNavArgument> = emptyList()
) {
    sealed class NevMenuDestination(route: String, @StringRes titleRes: Int) :
            AppDestination(route, titleRes)

    //navigationsziel Home Seite
    data object HomeDestination : NavMenuDestination("home", R.string.home_title)
    data object ShowObjectsDestination : NavMenuDestination("showObejcts", R.string.showObjects)
}