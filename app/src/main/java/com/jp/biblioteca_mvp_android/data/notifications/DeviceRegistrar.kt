package com.jp.biblioteca_mvp_android.data.notifications

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.jp.biblioteca_mvp_android.data.local.DeviceTokenStore
import com.jp.biblioteca_mvp_android.data.remote.BiblioApiService
import com.jp.biblioteca_mvp_android.data.remote.dto.DeviceRequestDto
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

@Singleton
class DeviceRegistrar @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val api: BiblioApiService,
    private val sessionRepository: SessionRepository,
    private val tokenStore: DeviceTokenStore,
) {
    suspend fun registerSavedToken() {
        if (sessionRepository.sessionFlow.first() == null) {
            return
        }

        val token = tokenStore.getToken() ?: currentToken() ?: return
        tokenStore.saveToken(token)
        runCatching {
            api.registerDevice(
                DeviceRequestDto(
                    token = token,
                    platform = "android",
                ),
            )
        }
    }

    suspend fun onNewToken(token: String) {
        tokenStore.saveToken(token)
        if (sessionRepository.sessionFlow.first() == null) {
            return
        }

        runCatching {
            api.registerDevice(
                DeviceRequestDto(
                    token = token,
                    platform = "android",
                ),
            )
        }
    }

    suspend fun unregister() {
        val token = tokenStore.getToken() ?: return
        runCatching {
            api.unregisterDevice(token)
        }
    }

    private suspend fun currentToken(): String? {
        if (FirebaseApp.getApps(context).isEmpty()) {
            return null
        }

        return runCatching {
            withTimeoutOrNull(10_000) {
                suspendCancellableCoroutine { continuation ->
                    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                        if (!continuation.isActive) {
                            return@addOnCompleteListener
                        }

                        if (task.isSuccessful) {
                            continuation.resume(task.result)
                        } else {
                            continuation.resume(null)
                        }
                    }
                }
            }
        }.getOrNull()
    }
}
