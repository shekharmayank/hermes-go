package com.mnksh.hermesgo.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mnksh.hermesgo.MainActivity
import com.mnksh.hermesgo.R
import com.mnksh.hermesgo.service.StreamStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val nm = NotificationManagerCompat.from(context)

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hermes Chat",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications for chat streaming and responses"
                setShowBadge(true)
            }
            val sys = context.getSystemService(NotificationManager::class.java)
            sys?.createNotificationChannel(channel)

            val highChannel = NotificationChannel(
                CHANNEL_ID_HIGH,
                "Hermes Chat - Responses",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications when the agent finishes responding"
                setShowBadge(true)
            }
            sys?.createNotificationChannel(highChannel)
        }
    }

    fun buildStreamingNotification(
        sessionId: String,
        status: StreamStatus.Streaming
    ): android.app.Notification {
        ensureChannel()
        val title = "Hermes"
        val text = when {
            !status.toolName.isNullOrBlank() -> "Using: ${status.toolName}"
            else -> "Thinking..."
        }
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setProgress(0, 0, true)
            .setContentIntent(buildOpenChatIntent(sessionId))
            .build()
    }

    fun buildCompletionNotification(
        sessionId: String,
        preview: String?
    ): android.app.Notification {
        ensureChannel()
        val title = "Hermes responded"
        val text = preview?.take(140)?.ifBlank { "Tap to open the chat" } ?: "Tap to open the chat"
        return NotificationCompat.Builder(context, CHANNEL_ID_HIGH)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setContentIntent(buildOpenChatIntent(sessionId))
            .build()
    }

    fun buildErrorNotification(
        sessionId: String,
        message: String
    ): android.app.Notification {
        ensureChannel()
        return NotificationCompat.Builder(context, CHANNEL_ID_HIGH)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Hermes stream failed")
            .setContentText(message.take(140))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(buildOpenChatIntent(sessionId))
            .build()
    }

    private fun buildOpenChatIntent(sessionId: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("hermesgo://chat/$sessionId")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(
            context,
            sessionId.hashCode(),
            intent,
            flags
        )
    }

    fun notify(id: Int, notification: android.app.Notification) {
        runCatching {
            if (nm.areNotificationsEnabled()) {
                nm.notify(id, notification)
            }
        }
    }

    fun cancel(id: Int) {
        nm.cancel(id)
    }

    companion object {
        const val CHANNEL_ID = "hermes_chat_streaming"
        const val CHANNEL_ID_HIGH = "hermes_chat_responses"
    }
}
