package com.mnksh.hermesgo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mnksh.hermesgo.ui.screen.chat.ChatScreen
import com.mnksh.hermesgo.ui.screen.home.HomeScreen
import com.mnksh.hermesgo.ui.screen.servers.ServerEditScreen
import com.mnksh.hermesgo.ui.screen.servers.ServersScreen
import com.mnksh.hermesgo.ui.screen.settings.SettingsScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToChat = { sessionId ->
                    navController.navigate(Screen.Chat.createRoute(sessionId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToServers = {
                    // Use the same bottom-nav pattern as the bottom bar so the
                    // back stack stays consistent (single Servers entry, not a
                    // duplicate on top of the existing Home one). This is
                    // what lets the bottom-nav "Home" button pop back cleanly.
                    navController.navigate(Screen.Servers.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = false
                            saveState = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.Servers.route) {
            ServersScreen(
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.ServerEdit.createRoute(id)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.ServerEdit.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val idStr = backStackEntry.arguments?.getString("id") ?: return@composable
            val id = idStr.toLongOrNull() ?: return@composable
            ServerEditScreen(
                connectionId = id,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen()
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: return@composable
            ChatScreen(
                sessionId = sessionId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
