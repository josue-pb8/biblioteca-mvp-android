package com.jp.biblioteca_mvp_android.domain.usecase

import javax.inject.Inject

import com.jp.biblioteca_mvp_android.domain.model.ContactMessage
import com.jp.biblioteca_mvp_android.domain.model.Credentials
import com.jp.biblioteca_mvp_android.domain.model.Registration
import com.jp.biblioteca_mvp_android.domain.model.Session
import com.jp.biblioteca_mvp_android.domain.repository.AuthRepository
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(credentials: Credentials): Result<Session> {
        return authRepository
            .login(credentials)
            .onSuccess { session ->
                sessionRepository.saveSession(session)
                sessionRepository.saveBiometricSession(session)
            }
    }
}

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(registration: Registration): Result<Session> {
        return authRepository
            .register(registration)
            .onSuccess { session ->
                sessionRepository.saveSession(session)
                sessionRepository.saveBiometricSession(session)
            }
    }
}

class SendContactMessageUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(message: ContactMessage): Result<Unit> {
        return authRepository.sendContactMessage(message)
    }
}

class LogoutUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke() {
        sessionRepository.clearSession()
    }
}

