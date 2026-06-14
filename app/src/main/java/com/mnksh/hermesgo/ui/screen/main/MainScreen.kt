package com.mnksh.hermesgo.ui.screen.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mnksh.hermesgo.ui.navigation.BottomNavBar
import com.mnksh.hermesgo.ui.navigation.NavGraph
import com.mnksh.hermesgo.ui.navigation.Screen

private val bottomBarRoutes = setOf(
    Screen.Home.route,
    Screen.Servers.route,
    Screen.Settings.route
)

@Composable
fun MainScreen(
    pendingSessionIdFromDeepLink: String? = null,
    onDeepLinkConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomBarRoutes

    LaunchedEffect(pendingSessionIdFromDeepLink) {
        val sessionId = pendingSessionIdFromDeepLink
        if (!sessionId.isNullOrBlank()) {
            val current = navController.currentDestination?.route
            if (current != Screen.Chat.createRoute(sessionId)) {
                navController.navigate(Screen.Chat.createRoute(sessionId)) {
                    launchSingleTop = true
                }
            }
            onDeepLinkConsumed()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            NavGraph(navController = navController)
        }

        AnimatedVisibility(
            visible = showBottomBar,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            BottomNavBar(
                navController = navController,
                modifier = Modifier.navigationBarsPadding()
            )
        }
    }
}
