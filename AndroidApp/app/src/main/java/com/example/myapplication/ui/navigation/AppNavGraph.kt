package com.example.myapplication.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation

//Die Seiten auf die navigiert wird
import com.example.myapplication.R
import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.showObjects.ShowObjectsScreen

@Composable
fun AppNavHost (
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = RootGraph.Home.route
    ) {
        navigation(
            route = RootGraph.Home.route,
            startDestination = RootGraph.Home.startingDestination.route
        ) {
            composable(AppDestination.HomeDestination.route) {HomeScreen(navController)}
        }

        navigation(
            route = RootGraph.ShowObjects.route,
            startDestination = RootGraph.ShowObjects.startingDestination.route
        ) {
            composable(AppDestination.ShowObjectsDestination.route) {ShowObjectsScreen(navController)}
        }
    }
}


sealed class RootGraph(
    val route: String,
    val startingDestination: AppDestination.NavMenuDestination
) {
    //start Destinatins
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
    sealed class NavMenuDestination(route: String, @StringRes titleRes: Int) :
            AppDestination(route, titleRes)

    //navigationsziel Home Seite
    data object HomeDestination : NavMenuDestination("home", R.string.home_title)
    data object ShowObjectsDestination : NavMenuDestination("showObejcts", R.string.showObjects)
}

private fun NavDestination?.isInGraph(graphRoute: String): Boolean =
    this?.hierarchy?.any { it.route == graphRoute } == true

fun AppDestination.NavMenuDestination.toGraphRoute(): String = when (this) {
    AppDestination.HomeDestination -> RootGraph.Home.route
    AppDestination.ShowObjectsDestination -> RootGraph.ShowObjects.route
}


fun NavHostController.navigateTopLevel(dest: com.example.myapplication.ui.navigation.AppDestination.NavMenuDestination) =
    navigateTopLevel(dest.toGraphRoute())

fun NavHostController.navigateTopLevel(graphRoute: String) {

    if (currentBackStackEntry?.destination.isInGraph(graphRoute)) return

    navigate(graphRoute) {
        launchSingleTop = true
        restoreState = true
        popUpTo(graph.findStartDestination().id) { saveState = true }
    }
}