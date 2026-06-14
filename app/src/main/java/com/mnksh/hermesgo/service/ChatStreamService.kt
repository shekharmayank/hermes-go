package com.mnksh.hermesgo.service

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.mnksh.hermesgo.notification.ChatNotificationManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ChatStreamService : Service() {

    @Inject lateinit var streamState: ChatStreamState
    @Inject lateinit var notificationManager: ChatNotificationManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var stateJob: Job? = null
    private var currentSessionId: String? = null
    private var lastPreview: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        notificationManager.ensureChannel()
        stateJob = scope.launch {
            streamState.status.collectLatest { status ->
                handleStatusChange(status)
            }
        }
    }

    private fun handleStatusChange(status: StreamStatus) {
        when (status) {
            is StreamStatus.Idle -> {
                stopSelfIfStarted()
            }
            is StreamStatus.Streaming -> {
                currentSessionId = status.sessionId
                val notif = notificationManager.buildStreamingNotification(status.sessionId, status)
                startInForeground(status.sessionId.hashCode(), notif)
            }
            is StreamStatus.Completed -> {
                val sessionId = status.sessionId
                val notif = notificationManager.buildCompletionNotification(
                    sessionId = sessionId,
                    preview = lastPreview
                )
                notificationManager.notify(sessionId.hashCode(), notif)
                currentSessionId = null
                lastPreview = null
                stopSelfIfStarted()
            }
            is StreamStatus.Error -> {
                val sessionId = status.sessionId
                val notif = notificationManager.buildErrorNotification(sessionId, status.message)
                notificationManager.notify(sessionId.hashCode(), notif)
                currentSessionId = null
                lastPreview = null
                stopSelfIfStarted()
            }
            is StreamStatus.Stopped -> {
                currentSessionId = null
                lastPreview = null
                stopSelfIfStarted()
            }
        }
    }

    private fun startInForeground(notificationId: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(notificationId, notification)
        }
    }

    private fun stopSelfIfStarted() {
        if (currentSessionId == null) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        stateJob?.cancel()
        super.onDestroy()
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, ChatStreamService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, ChatStreamService::class.java)
            context.stopService(intent)
        }
    }
}
