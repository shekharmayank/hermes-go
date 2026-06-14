package com.mnksh.hermesgo

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.mnksh.hermesgo.ui.screen.main.MainScreen
import com.mnksh.hermesgo.ui.theme.HermesGoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* no-op; user can deny, we just won't show notifications */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()
        val pendingDeepLink = extractDeepLinkSessionId(intent)
        setContent {
            HermesGoTheme {
                var deepLink by remember { mutableStateOf<String?>(pendingDeepLink) }
                MainScreen(
                    pendingSessionIdFromDeepLink = deepLink,
                    onDeepLinkConsumed = { deepLink = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val newDeepLink = extractDeepLinkSessionId(intent)
        if (newDeepLink != null) {
            setContent {
                HermesGoTheme {
                    var deepLink by remember { mutableStateOf<String?>(newDeepLink) }
                    MainScreen(
                        pendingSessionIdFromDeepLink = deepLink,
                        onDeepLinkConsumed = { deepLink = null }
                    )
                }
            }
        }
    }

    private fun extractDeepLinkSessionId(intent: Intent?): String? {
        intent ?: return null
        val data: Uri = intent.data ?: return null
        if (data.scheme != "hermesgo") return null
        if (data.host != "chat") return null
        val path = data.pathSegments.firstOrNull() ?: data.lastPathSegment
        return path?.takeIf { it.isNotBlank() }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
