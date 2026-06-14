package com.mnksh.hermesgo.domain.model

data class ConnectionConfig(
    val id: Long = 0,
    val label: String,
    val host: String,
    val gatewayPort: Int = 8642,
    val dashboardPort: Int = 9119,
    val useTls: Boolean = false,
    val apiKey: String,
    val isActive: Boolean = false
) {
    val gatewayBaseUrl: String
        get() = "${scheme}://$host:$gatewayPort"

    val dashboardBaseUrl: String
        get() = "${scheme}://$host:$dashboardPort"

    private val scheme: String
        get() = if (useTls) "https" else "http"
}
