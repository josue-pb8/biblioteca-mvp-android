package com.jp.biblioteca_mvp_android.data.repository

import javax.inject.Inject
import javax.inject.Singleton

import com.jp.biblioteca_mvp_android.BuildConfig
import com.jp.biblioteca_mvp_android.data.remote.BiblioApiService
import com.jp.biblioteca_mvp_android.data.remote.dto.toDomain
import com.jp.biblioteca_mvp_android.data.remote.dto.toDto
import com.jp.biblioteca_mvp_android.domain.model.ContactMessage
import com.jp.biblioteca_mvp_android.domain.model.Credentials
import com.jp.biblioteca_mvp_android.domain.model.Registration
import com.jp.biblioteca_mvp_android.domain.model.Session
import com.jp.biblioteca_mvp_android.domain.repository.AuthRepository

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: BiblioApiService,
) : AuthRepository {
    override suspend fun login(credentials: Credentials): Result<Session> {
        return runCatching {
            api.login(credentials.toDto()).toDomain()
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }

            if (credentials.email.contains("admin")) {
                FakeData.librarianSession
            } else {
                val fallbackName = credentials.email
                    .substringBefore("@")
                    .ifBlank { "Usuario" }

                FakeData.demoSession.copy(
                    user = FakeData.demoSession.user.copy(
                        email = credentials.email,
                        name = fallbackName,
                    ),
                )
            }
        }
    }

    override suspend fun register(registration: Registration): Result<Session> {
        return runCatching {
            api.register(registration.toDto()).toDomain()
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }

            FakeData.demoSession.copy(
                user = FakeData.demoSession.user.copy(
                    id = FakeData.newId("u"),
                    name = registration.name,
                    email = registration.email,
                ),
            )
        }
    }

    override suspend fun sendContactMessage(message: ContactMessage): Result<Unit> {
        return runCatching {
            api.sendContact(message.toDto())
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }
        }
    }
}

