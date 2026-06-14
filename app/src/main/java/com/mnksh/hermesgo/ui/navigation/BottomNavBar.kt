package com.mnksh.hermesgo.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

sealed class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
) {
    data object Home : BottomNavItem(Screen.Home, "Home", Icons.Filled.Home)
    data object Servers : BottomNavItem(Screen.Servers, "Servers", Icons.Filled.Dns)
    data object Settings : BottomNavItem(Screen.Settings, "Settings", Icons.Filled.Settings)

    companion object {
        val all = listOf(Home, Servers, Settings)
    }
}

@Composable
fun BottomNavBar(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val context = LocalContext.current

    NavigationBar(modifier = modifier) {
        BottomNavItem.all.forEach { item ->
            val selected = currentRoute == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    android.util.Log.d(
                        "BottomNav",
                        "tap ${item.label} (selected=$selected, currentRoute=$currentRoute)"
                    )
                    if (selected) {
                        // Tapping the already-selected tab: pop back to its start
                        // entry (clears any nested sub-screens like ServerEdit).
                        navController.popBackStack(item.screen.route, inclusive = false)
                        return@NavigationBarItem
                    }
                    // Use a clean, well-tested bottom-nav pattern: pop everything
                    // up to (and keeping) the graph's start destination, then push
                    // the target with single-top. We deliberately avoid
                    // `saveState` + `restoreState` here because that combination
                    // has been observed to cause the wrong destination to be
                    // displayed after the very first cross-tab navigation
                    // (e.g. Home -> Servers -> Home would leave the user
                    // visually on Servers, with the next Home tap then going
                    // back to Servers rather than Home).
                    navController.navigate(item.screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = false
                            saveState = false
                        }
                        launchSingleTop = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}
