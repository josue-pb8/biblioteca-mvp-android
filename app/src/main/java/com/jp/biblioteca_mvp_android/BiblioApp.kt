package com.jp.biblioteca_mvp_android

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.jp.biblioteca_mvp_android.data.notifications.DeviceRegistrar
import com.jp.biblioteca_mvp_android.data.notifications.NotificationHelper
import com.jp.biblioteca_mvp_android.data.notifications.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class BiblioApp : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var deviceRegistrar: DeviceRegistrar

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        notificationHelper.ensureChannel()
        reminderScheduler.ensureScheduled()
        applicationScope.launch {
            runCatching {
                deviceRegistrar.registerSavedToken()
            }
        }
    }
}
