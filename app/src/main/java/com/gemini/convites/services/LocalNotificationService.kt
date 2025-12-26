package com.gemini.convites.services

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.gemini.convites.MainActivity
import com.gemini.convites.models.Invite
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class LocalNotificationService(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Notificações de Convites",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificações sobre vencimento de convites"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun scheduleExpirationNotifications(invites: List<Invite>) {
        invites.forEach { invite ->
            val daysUntilExpiration = calculateDaysUntilExpiration(invite.expirationDate)

            // Notificar se faltam 7 dias
            if (daysUntilExpiration == 7L) {
                showNotification(
                    id = invite.id,
                    title = "Convite próximo de expirar",
                    message = "${invite.clientName} expira em 7 dias"
                )
            }

            // Notificar se faltam 1 dia
            if (daysUntilExpiration == 1L) {
                showNotification(
                    id = invite.id + 1000,
                    title = "Convite expira amanhã!",
                    message = "${invite.clientName} expira amanhã"
                )
            }

            // Notificar se expirou
            if (daysUntilExpiration == 0L) {
                showNotification(
                    id = invite.id + 2000,
                    title = "Convite expirado",
                    message = "${invite.clientName} expirou hoje"
                )
            }
        }
    }

    private fun showNotification(id: Int, title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .build()

        notificationManager.notify(id, notification)
    }

    private fun calculateDaysUntilExpiration(expirationDate: String): Long {
        return try {
            val formatter = DateTimeFormatter.ISO_DATE
            val expDate = LocalDate.parse(expirationDate, formatter)
            val today = LocalDate.now()
            ChronoUnit.DAYS.between(today, expDate)
        } catch (e: Exception) {
            0L
        }
    }

    companion object {
        private const val CHANNEL_ID = "gemini_convites_notifications"
    }
}

// Broadcast Receiver para notificações agendadas
class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context != null) {
            val title = intent?.getStringExtra("title") ?: "Convites Gemini"
            val message = intent?.getStringExtra("message") ?: ""
            val notificationId = intent?.getIntExtra("id", 1) ?: 1

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    "gemini_convites_notifications",
                    "Notificações de Convites",
                    NotificationManager.IMPORTANCE_HIGH
                )
                notificationManager.createNotificationChannel(channel)
            }

            val notification = NotificationCompat.Builder(context, "gemini_convites_notifications")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVibrate(longArrayOf(0, 500, 250, 500))
                .build()

            notificationManager.notify(notificationId, notification)
        }
    }
}
