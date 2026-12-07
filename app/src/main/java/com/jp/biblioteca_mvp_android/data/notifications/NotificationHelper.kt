package com.jp.biblioteca_mvp_android.data.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.jp.biblioteca_mvp_android.MainActivity
import com.jp.biblioteca_mvp_android.R
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.notifications.ReminderType
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val channelId = "biblio_alerts"

    fun ensureChannel() {
        val channel = NotificationChannel(
            channelId,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }

        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    fun showLoanReminder(loan: Loan, type: ReminderType): Boolean {
        val dueDate = formatDate(loan.dueDate)
        val title: String
        val body: String

        when (type) {
            ReminderType.TWO_DAYS_BEFORE -> {
                title = context.getString(R.string.notification_due_soon_title)
                body = context.getString(
                    R.string.notification_due_soon_body,
                    loan.bookTitle,
                    dueDate,
                )
            }

            ReminderType.DUE_TODAY -> {
                title = context.getString(R.string.notification_due_today_title)
                body = context.getString(
                    R.string.notification_due_today_body,
                    loan.bookTitle,
                )
            }
        }

        val notificationId = (loan.id.hashCode() * 31 + type.ordinal) and Int.MAX_VALUE
        return showNotification(notificationId, title, body)
    }

    fun showMessage(title: String, body: String): Boolean {
        val notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        return showNotification(notificationId, title, body)
    }

    private fun showNotification(notificationId: Int, title: String, body: String): Boolean {
        if (!canPostNotifications()) {
            return false
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat
            .Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        }.getOrDefault(false)
    }

    private fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }

        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun formatDate(raw: String): String {
        return runCatching {
            LocalDate.parse(raw).format(
                DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-ES")),
            )
        }.getOrDefault(raw)
    }
}
