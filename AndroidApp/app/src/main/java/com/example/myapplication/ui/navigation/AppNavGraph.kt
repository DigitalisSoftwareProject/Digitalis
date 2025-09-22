package com.example.myapplication.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation

//Die Seiten auf die navigiert wird
import com.example.myapplication.R
import com.example.myapplication.ui.formFillout.FormFilloutScreen
import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.dataObjects.ShowDataObjectsScreen
import com.example.myapplication.ui.loginRegistration.LoginRegistrationScreen
import com.example.myapplication.ui.dataObjects.DataObjectDetailScreen

@Composable
fun AppNavHost (
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = RootGraph.LoginRegistration.route
    ) {
        //eine Navigation für die Startseite
        navigation(
            route = RootGraph.Home.route,
            startDestination = RootGraph.Home.startingDestination.route
        ) {
            composable(AppDestination.HomeDestination.route) {HomeScreen(navController)}
        }

        //eine navigation für die ShowDataObjects Seite
        navigation(
            route = RootGraph.ShowDataObjects.route,
            startDestination = RootGraph.ShowDataObjects.startingDestination.route
        ) {
            composable(AppDestination.ShowDataObjectsDestination.route) {ShowDataObjectsScreen(navController)}
        }

        //eine navigation für die FormFillout Seite
        navigation(
            route = RootGraph.FormFillout.route,
            startDestination = RootGraph.FormFillout.startingDestination.route
        ) {
            composable (AppDestination.FormFilloutDestination.route) { FormFilloutScreen(navController) }
        }

        //eine navigation für die Login Seite
        navigation(
            route = RootGraph.LoginRegistration.route,
            startDestination = RootGraph.LoginRegistration.startingDestination.route
        ) {
            composable(AppDestination.LoginRegistrationDestination.route) { LoginRegistrationScreen(navController)}
        }

        //eine navigatin für ein Objekt
        navigation(
            route = RootGraph.DataObjectDetail.route,
            startDestination = RootGraph.DataObjectDetail.startingDestination.route
        ) {
            composable(AppDestination.DataObjectDetailDestination.route) { DataObjectDetailScreen(navController)}
        }
    }
}


sealed class RootGraph(
    val route: String,
    val startingDestination: AppDestination.NavMenuDestination
) {
    //start Destinatins
    data object Home        : RootGraph("home_graph", AppDestination.HomeDestination)
    data object ShowDataObjects : RootGraph("showDataObjects_graph", AppDestination.ShowDataObjectsDestination)
    data object FormFillout : RootGraph("formFillout_graph", AppDestination.FormFilloutDestination)
    data object LoginRegistration : RootGraph("loginRegistration_graph", AppDestination.LoginRegistrationDestination)
    data object DataObjectDetail : RootGraph("dataObjectDetail_graph", AppDestination.DataObjectDetailDestination)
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

    //Navigationsziele
    data object HomeDestination : NavMenuDestination("home", R.string.home_title)
    data object ShowDataObjectsDestination : NavMenuDestination("showDataObejcts", R.string.showDataObjects_title)
    data object FormFilloutDestination : NavMenuDestination("formFillout", R.string.formFillout_title)
    data object LoginRegistrationDestination : NavMenuDestination("loginRegistration", R.string.loginRegistration_title)
    data object DataObjectDetailDestination : NavMenuDestination("dataObjectDetail", R.string.dataObjectDetail_title)

}

private fun NavDestination?.isInGraph(graphRoute: String): Boolean =
    this?.hierarchy?.any { it.route == graphRoute } == true

fun AppDestination.NavMenuDestination.toGraphRoute(): String = when (this) {
    //Funktionen die die routen erstellen
    AppDestination.HomeDestination -> RootGraph.Home.route
    AppDestination.ShowDataObjectsDestination -> RootGraph.ShowDataObjects.route
    AppDestination.FormFilloutDestination -> RootGraph.FormFillout.route
    AppDestination.LoginRegistrationDestination -> RootGraph.LoginRegistration.route
    AppDestination.DataObjectDetailDestination -> RootGraph.DataObjectDetail.route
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