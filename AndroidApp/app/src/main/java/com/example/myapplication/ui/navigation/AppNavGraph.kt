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
import com.example.myapplication.ui.formDetail.FormDetailScreen
import com.example.myapplication.ui.formFillout.FormFilloutScreen
import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.loginRegistration.LoginScreen
import com.example.myapplication.ui.loginRegistration.LoginViewModel
import com.example.myapplication.ui.loginRegistration.RegistrationScreen
import com.example.myapplication.ui.loginRegistration.RegistrationViewModel
import com.example.myapplication.ui.openDataObjects.DataObjectDetailScreen
import com.example.myapplication.ui.openDataObjects.ShowDataObjectsScreen
import com.example.myapplication.ui.openDataObjects.ShowMyDataObjectsScreen
import com.example.myapplication.ui.revision.RevisionScreen


@Composable
fun AppNavHost (
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    registrationViewModel: RegistrationViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = RootGraph.Login.route
    ) {
        //eine Navigation für die Startseite
        navigation(
            route = RootGraph.Home.route,
            startDestination = RootGraph.Home.startingDestination.route
        ) {
            composable(AppDestination.HomeDestination.route) {HomeScreen(navController,  navigateBack = { navController.popBackStack() })}
        }

        //eine navigation für die ShowDataObjects Seite
        navigation(
            route = RootGraph.ShowDataObjects.route,
            startDestination = RootGraph.ShowDataObjects.startingDestination.route
        ) {
            composable(AppDestination.ShowDataObjectsDestination.route) {ShowDataObjectsScreen(navController)}
        }

        //eine navigation für die ShowMyDataObjects Seite
        navigation(
            route = RootGraph.ShowMyDataObjects.route,
            startDestination = RootGraph.ShowMyDataObjects.startingDestination.route
        ) {
            composable(AppDestination.ShowMyDataObjectsDestination.route) {ShowMyDataObjectsScreen(navController)}
        }

        //eine navigation für die FormFillout Seite
        navigation(
            route = RootGraph.FormFillout.route,
            startDestination = RootGraph.FormFillout.startingDestination.route
        ) {
            composable (AppDestination.FormFilloutDestination.route) { FormFilloutScreen(navController, navigateBack = { navController.popBackStack()}) }
        }

        //eine navigation für die Login Seite
        navigation(
            route = RootGraph.Login.route,
            startDestination = RootGraph.Login.startingDestination.route
        ) {
            composable(AppDestination.LoginDestination.route) {
                LoginScreen(navController, loginViewModel)
            }
        }

        //eine navigation für die Register Seite
        navigation(
            route = RootGraph.Registration.route,
            startDestination = RootGraph.Registration.startingDestination.route
        ) {
            composable(AppDestination.RegistrationDestination.route) {
                RegistrationScreen(navController, registrationViewModel)  // Use the new screen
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

        //navigation für eine Revision
        navigation(
            route = RootGraph.Revision.route,
            startDestination = RootGraph.Revision.startingDestination.route
        ) {
            composable(
                route = AppDestination.RevisionDestination.route,
                arguments = AppDestination.RevisionDestination.arguments
            ) { backStackEntry ->
                val oldDataObjectId = backStackEntry.arguments?.getLong(RouteArgs2.OLD_DATAOBJECT_ID) ?: 0
                RevisionScreen(
                    navController = navController,
                    oldDataObjectId = oldDataObjectId,
                    navigateBack = { navController.popBackStack() }
                )
            }
        }

        //eine navigatin für ein Form
        navigation(
            route = RootGraph.FormDetail.route,
            startDestination = RootGraph.FormDetail.startingDestination.route
        ) {
            composable(
                route = AppDestination.FormDetailDestination.route,
                arguments = AppDestination.FormDetailDestination.arguments
            ) { backStackEntry ->
                val fromName = backStackEntry.arguments?.getString(RouteArgs1.FORM_NAME) ?: ""
                FormDetailScreen(
                    navController = navController,
                    formName = fromName,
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
    data object ShowMyDataObjects : RootGraph("showMyDataObjects_graph", AppDestination.ShowMyDataObjectsDestination)
    data object FormFillout : RootGraph("formFillout_graph", AppDestination.FormFilloutDestination)
    data object Login : RootGraph("login_graph", AppDestination.LoginDestination)
    data object DataObjectDetail : RootGraph("dataObjectDetail_graph", AppDestination.ShowDataObjectsDestination)
    data object Revision : RootGraph("Revision_graph", AppDestination.ShowMyDataObjectsDestination)
    data object FormDetail : RootGraph("formDetail_graph", AppDestination.FormFilloutDestination)

    data object Registration : RootGraph("registration_graph", AppDestination.RegistrationDestination)
}


//TODO Anpassen
object RouteArgs {const val DATAOBJECT_ID = "dataObjectId"}
object RouteArgs1 {const val FORM_NAME = "formName"}
object RouteArgs2 {const val OLD_DATAOBJECT_ID = "dataObjectId"}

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
    data object ShowMyDataObjectsDestination : NavMenuDestination("showDataObejcts", R.string.showMyDataObjects_title)
    data object FormFilloutDestination : NavMenuDestination("formFillout", R.string.formFillout_title)
    data object LoginDestination : NavMenuDestination("login", R.string.loginRegistration_title)
    data object RegistrationDestination : NavMenuDestination("registration", R.string.registration_title)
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

    data object RevisionDestination : AppDestination(
        route = "oldDataObject/{${RouteArgs2.OLD_DATAOBJECT_ID}}",
        titleRes = R.string.revision_title,
        arguments = listOf(
            navArgument(RouteArgs2.OLD_DATAOBJECT_ID) { type = NavType.LongType }
        )
    ) {
        const val ARG_ID = "oldDataObjectId"
        fun createRoute(id: Long) = "oldDataObject/$id"
    }

    data object FormDetailDestination : AppDestination(
        route = "form/{${RouteArgs1.FORM_NAME}}",
        titleRes = R.string.formObjectDetail_title,
        arguments = listOf(
            navArgument(RouteArgs1.FORM_NAME) { type = NavType.StringType }
        )
    ) {
        const val ARG_ID = "formName"
        fun createRoute(name: String) = "form/$name"
    }
}

private fun NavDestination?.isInGraph(graphRoute: String): Boolean =
    this?.hierarchy?.any { it.route == graphRoute } == true

fun AppDestination.NavMenuDestination.toGraphRoute(): String = when (this) {
    //Funktionen die die routen erstellen
    AppDestination.HomeDestination -> RootGraph.Home.route
    AppDestination.ShowDataObjectsDestination -> RootGraph.ShowDataObjects.route
    AppDestination.ShowMyDataObjectsDestination -> RootGraph.ShowMyDataObjects.route
    AppDestination.FormFilloutDestination -> RootGraph.FormFillout.route
    AppDestination.LoginDestination -> RootGraph.Login.route
    AppDestination.RegistrationDestination -> RootGraph.Registration.route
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