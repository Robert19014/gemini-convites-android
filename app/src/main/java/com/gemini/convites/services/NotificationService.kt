package com.gemini.convites.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class GeminiNotificationService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Handle notification
        remoteMessage.notification?.let { notification ->
            sendNotification(
                title = notification.title ?: "Convites Gemini",
                body = notification.body ?: "",
                data = remoteMessage.data
            )
        }

        // Handle data message
        if (remoteMessage.data.isNotEmpty()) {
            val title = remoteMessage.data["title"] ?: "Convites Gemini"
            val body = remoteMessage.data["body"] ?: ""
            sendNotification(title, body, remoteMessage.data)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send token to your backend
        sendTokenToServer(token)
    }

    private fun sendNotification(
        title: String,
        body: String,
        data: Map<String, String> = emptyMap()
    ) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Convites Gemini",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificações de convites"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun sendTokenToServer(token: String) {
        // TODO: Send token to your backend for push notifications
        // This would typically be done via an API call
    }

    companion object {
        private const val CHANNEL_ID = "gemini_convites_channel"
        private const val NOTIFICATION_ID = 1
    }
}

// Helper class to schedule expiration notifications
class ExpirationNotificationScheduler(private val context: Context) {

    fun scheduleExpirationNotifications(invites: List<com.gemini.convites.models.Invite>) {
        // Schedule notifications for invites expiring in 7 days
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        invites.forEach { invite ->
            val daysUntilExpiration = calculateDaysUntilExpiration(invite.expirationDate)

            if (daysUntilExpiration in 1..7) {
                val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("Convite próximo de expirar")
                    .setContentText("${invite.clientName} - Expira em $daysUntilExpiration dias")
                    .setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .build()

                notificationManager.notify(invite.id, notification)
            }
        }
    }

    private fun calculateDaysUntilExpiration(expirationDate: String): Long {
        return try {
            val formatter = java.time.format.DateTimeFormatter.ISO_DATE
            val expDate = java.time.LocalDate.parse(expirationDate, formatter)
            val today = java.time.LocalDate.now()
            java.time.temporal.ChronoUnit.DAYS.between(today, expDate)
        } catch (e: Exception) {
            0L
        }
    }

    companion object {
        private const val CHANNEL_ID = "gemini_convites_channel"
    }
}
