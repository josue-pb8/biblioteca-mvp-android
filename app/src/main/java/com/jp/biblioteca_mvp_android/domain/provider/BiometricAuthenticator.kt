package com.jp.biblioteca_mvp_android.domain.provider

data class BiometricResult(
    val success: Boolean,
    val errorMessage: String? = null,
)

interface BiometricAuthenticator {
    fun canAuthenticate(): Boolean

    suspend fun authenticate(): BiometricResult
}
