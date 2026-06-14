package com.mnksh.hermesgo.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Servers : Screen("servers")
    data object ServerEdit : Screen("servers/edit/{id}") {
        fun createRoute(id: Long? = null) = "servers/edit/${id ?: "new"}"
    }
    data object Settings : Screen("settings")
    data object Chat : Screen("chat/{sessionId}") {
        fun createRoute(sessionId: String) = "chat/$sessionId"
    }
}
