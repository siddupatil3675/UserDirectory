package com.example.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.presentation.ui.userdetail.UserDetailScreen
import com.example.presentation.ui.userlist.UserListScreen

/**
 * Sets up the central navigation graph for the application.
 *
 * This function defines the navigation flow between different screens using Jetpack Compose Navigation.
 * It manages the [NavHost] and configures transitions between:
 * - [AppRoute.UserList]: The main screen displaying a list of users.
 * - [AppRoute.UserDetail]: The detail screen for a specific user, identified by their ID.
 *
 * @param navController The [NavHostController] responsible for managing navigation stack and operations.
 * Defaults to a new controller created via [rememberNavController].
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.UserList
    ) {

        composable<AppRoute.UserList> {
            UserListScreen(
                onUserClick = { userId ->
                    navController.navigate(AppRoute.UserDetail(userId))
                }
            )
        }

        composable<AppRoute.UserDetail> {
            UserDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
