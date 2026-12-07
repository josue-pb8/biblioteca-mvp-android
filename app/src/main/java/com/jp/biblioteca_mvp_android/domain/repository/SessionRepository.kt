package com.jp.biblioteca_mvp_android.domain.repository

import com.jp.biblioteca_mvp_android.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    val sessionFlow: Flow<Session?>

    suspend fun saveSession(session: Session)

    suspend fun clearSession()

    suspend fun getToken(): String?

    suspend fun saveBiometricSession(session: Session)

    suspend fun getBiometricSession(): Session?
}
