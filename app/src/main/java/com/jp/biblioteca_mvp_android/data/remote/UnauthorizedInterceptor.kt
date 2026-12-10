package com.jp.biblioteca_mvp_android.data.remote

import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class UnauthorizedInterceptor constructor(
    private val sessionRepository: SessionRepository,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val hadToken = request.header("Authorization") != null
        val isLoginRequest = request.url.encodedPath.endsWith("/auth/login")

        if (response.code == 401 && hadToken && !isLoginRequest) {
            runBlocking {
                sessionRepository.clearSession()
            }
        }

        return response
    }
}
