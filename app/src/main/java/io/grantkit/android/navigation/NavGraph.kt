package io.grantkit.android.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import io.grantkit.android.ui.grants.GrantDetailScreen
import io.grantkit.android.ui.grants.GrantsListScreen

sealed class Screen(val route: String) {
    data object GrantsList : Screen("grants")
    data object GrantDetail : Screen("grant/{grantId}") {
        fun createRoute(grantId: String) = "grant/$grantId"
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    onSignOut: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.GrantsList.route
    ) {
        composable(Screen.GrantsList.route) {
            GrantsListScreen(
                onGrantClick = { grantId ->
                    navController.navigate(Screen.GrantDetail.createRoute(grantId))
                },
                onSignOut = onSignOut
            )
        }

        composable(
            route = Screen.GrantDetail.route,
            arguments = listOf(
                navArgument("grantId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val grantId = backStackEntry.arguments?.getString("grantId") ?: return@composable
            GrantDetailScreen(
                grantId = grantId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
