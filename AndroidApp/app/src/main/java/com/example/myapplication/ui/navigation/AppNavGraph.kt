package com.example.myapplication.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation

//Die Seiten auf die navigiert wird
import com.example.myapplication.R
import com.example.myapplication.ui.formFillout.FormFilloutScreen
import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.dataObjects.ShowDataObjectsScreen
import com.example.myapplication.ui.loginRegistration.LoginRegistrationScreen
import com.example.myapplication.ui.dataObjects.DataObjectDetailScreen
import com.example.myapplication.ui.loginRegistration.LoginRegistrationViewModel
import com.example.myapplication.network.api.FormService
import com.example.myapplication.ui.formDetail.FormDetailScreen

@Composable
fun AppNavHost (
    navController: NavHostController,
    loginViewModel: LoginRegistrationViewModel,
    formService: FormService,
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
            composable (AppDestination.FormFilloutDestination.route) {

                FormFilloutScreen(navController, formService)
            }
        }

        // In Bearbeitung (Mark)
        navigation(
            route = "formDetail_graph",
            startDestination = "formDetail/{formId}"
        ) {
            composable(
                route = "formDetail/{formId}",
                arguments = listOf(navArgument("formId") { type = NavType.LongType })
            ) { backStackEntry ->
                val formId = backStackEntry.arguments?.getLong("formId") ?: 0
                FormDetailScreen(
                    navController = navController,
                    formService = formService,
                    formId = formId
                )
            }
        }



        //eine navigation für die Login Seite
        navigation(
            route = RootGraph.LoginRegistration.route,
            startDestination = RootGraph.LoginRegistration.startingDestination.route
        ) {
            composable(AppDestination.LoginRegistrationDestination.route) {
                LoginRegistrationScreen(navController, loginViewModel)
            }
        }

        //eine navigatin für ein Objekt
        navigation(
            route = RootGraph.DataObjectDetail.route,
            startDestination = RootGraph.DataObjectDetail.startingDestination.route
        ) {
            composable(
                route = AppDestination.DataObjectDetailDestination.route,
                arguments = AppDestination.DataObjectDetailDestination.arguments
            ) { backStackEntry ->
                val dataObjectId = backStackEntry.arguments?.getLong(RouteArgs.DATAOBJECT_ID) ?: 0
                DataObjectDetailScreen(
                    navController = navController,
                    dataObjectId = dataObjectId,
                    navigateBack = { navController.popBackStack() }
                )
            }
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
    data object DataObjectDetail : RootGraph("dataObjectDetail_graph", AppDestination.ShowDataObjectsDestination)
}


//TODO Anpassen
object RouteArgs {const val DATAOBJECT_ID = "dataObjectId"}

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

    // Ist noch in Arbeit (Mark)
    data object FormDetailDestination : AppDestination(
        route = "formDetail/{formId}",
        titleRes = R.string.form_detail_title, // Musst du in strings.xml hinzufügen
        arguments = listOf(
            navArgument("formId") { type = NavType.LongType }
        )
    ) {
        fun createRoute(formId: Long) = "formDetail/$formId"
    }

    data object LoginRegistrationDestination : NavMenuDestination("loginRegistration", R.string.loginRegistration_title)
    data object DataObjectDetailDestination : AppDestination(
        route = "dataObject/{${RouteArgs.DATAOBJECT_ID}}",
        titleRes = R.string.dataObjectDetail_title,
        arguments = listOf(
            navArgument(RouteArgs.DATAOBJECT_ID) { type = NavType.LongType }
        )
    ) {
        const val ARG_ID = "dataObjectId"
        fun createRoute(id: Long) = "dataObject/$id"
    }
}

private fun NavDestination?.isInGraph(graphRoute: String): Boolean =
    this?.hierarchy?.any { it.route == graphRoute } == true

fun AppDestination.NavMenuDestination.toGraphRoute(): String = when (this) {
    //Funktionen die die routen erstellen
    AppDestination.HomeDestination -> RootGraph.Home.route
    AppDestination.ShowDataObjectsDestination -> RootGraph.ShowDataObjects.route
    AppDestination.FormFilloutDestination -> RootGraph.FormFillout.route
    AppDestination.LoginRegistrationDestination -> RootGraph.LoginRegistration.route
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