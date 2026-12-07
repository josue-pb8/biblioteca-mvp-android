package com.jp.biblioteca_mvp_android.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val Context.reminderDataStore by preferencesDataStore(name = "reminders")
private val Context.deviceDataStore by preferencesDataStore(name = "device")

@Singleton
class ReminderPreferences @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val sentRemindersKey = stringSetPreferencesKey("sent_reminders")
    private val mutex = Mutex()

    suspend fun wasSent(key: String): Boolean {
        return context.reminderDataStore.data.first()[sentRemindersKey]?.contains(key) == true
    }

    suspend fun markSent(key: String) {
        context.reminderDataStore.edit { preferences ->
            preferences[sentRemindersKey] = preferences[sentRemindersKey].orEmpty() + key
        }
    }

    suspend fun notifyOnce(key: String, notify: suspend () -> Boolean): Boolean {
        return mutex.withLock {
            if (wasSent(key)) {
                return@withLock false
            }

            val shown = notify()
            if (shown) {
                markSent(key)
            }
            shown
        }
    }
}

@Singleton
class DeviceTokenStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val tokenKey = stringPreferencesKey("fcm_token")

    suspend fun getToken(): String? {
        return context.deviceDataStore.data.first()[tokenKey]
    }

    suspend fun saveToken(token: String) {
        context.deviceDataStore.edit { preferences ->
            preferences[tokenKey] = token
        }
    }
}
