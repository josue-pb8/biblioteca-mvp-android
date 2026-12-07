package com.jp.biblioteca_mvp_android.data.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.jp.biblioteca_mvp_android.R
import com.jp.biblioteca_mvp_android.data.local.ReminderPreferences
import com.jp.biblioteca_mvp_android.domain.notifications.LoanReminderDecider
import com.jp.biblioteca_mvp_android.domain.notifications.ReminderType
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class BiblioFirebaseMessagingService : FirebaseMessagingService() {
    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var deviceRegistrar: DeviceRegistrar

    @Inject
    lateinit var reminderPreferences: ReminderPreferences

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch {
            runCatching {
                deviceRegistrar.onNewToken(token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        runBlocking(Dispatchers.IO) {
            runCatching {
                handleMessage(message)
            }
        }
    }

    private suspend fun handleMessage(message: RemoteMessage) {
        val data = message.data
        val loanId = data["loanId"]
        val dueDate = data["dueDate"]
        val reminderType = data["type"]?.let { type ->
            runCatching { ReminderType.valueOf(type) }.getOrNull()
        }

        val title = data["title"]
            ?: message.notification?.title
            ?: getString(R.string.notification_default_title)
        val body = data["body"]
            ?: message.notification?.body
            ?: getString(R.string.notification_default_body)

        if (loanId != null && dueDate != null && reminderType != null) {
            val key = LoanReminderDecider.reminderKey(loanId, dueDate, reminderType)
            reminderPreferences.notifyOnce(key) {
                notificationHelper.showMessage(title, body)
            }
            return
        }

        notificationHelper.showMessage(title, body)
    }
}
