package com.jp.biblioteca_mvp_android.domain.repository

import com.jp.biblioteca_mvp_android.domain.model.ContactMessage
import com.jp.biblioteca_mvp_android.domain.model.Credentials
import com.jp.biblioteca_mvp_android.domain.model.Registration
import com.jp.biblioteca_mvp_android.domain.model.Session

interface AuthRepository {
    suspend fun login(credentials: Credentials): Result<Session>

    suspend fun register(registration: Registration): Result<Session>

    suspend fun sendContactMessage(message: ContactMessage): Result<Unit>
}
