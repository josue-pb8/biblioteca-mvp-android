package com.jp.biblioteca_mvp_android.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jp.biblioteca_mvp_android.domain.model.Session
import com.jp.biblioteca_mvp_android.domain.model.User
import com.jp.biblioteca_mvp_android.domain.model.UserRole
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

@Singleton
class SessionDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SessionRepository {
    private val tokenKey = stringPreferencesKey("token")
    private val userIdKey = stringPreferencesKey("user_id")
    private val nameKey = stringPreferencesKey("name")
    private val emailKey = stringPreferencesKey("email")
    private val roleKey = stringPreferencesKey("role")

    private val biometricTokenKey = stringPreferencesKey("biometric_token")
    private val biometricUserIdKey = stringPreferencesKey("biometric_user_id")
    private val biometricNameKey = stringPreferencesKey("biometric_name")
    private val biometricEmailKey = stringPreferencesKey("biometric_email")
    private val biometricRoleKey = stringPreferencesKey("biometric_role")

    override val sessionFlow: Flow<Session?> = context.sessionDataStore.data.map { preferences ->
        val token = preferences[tokenKey] ?: return@map null
        val userId = preferences[userIdKey] ?: return@map null
        val name = preferences[nameKey].orEmpty()
        val email = preferences[emailKey].orEmpty()
        val role = runCatching {
            UserRole.valueOf(preferences[roleKey].orEmpty())
        }.getOrDefault(UserRole.READER)

        val user = User(
            id = userId,
            name = name,
            email = email,
            role = role,
        )

        Session(
            token = token,
            user = user,
        )
    }

    override suspend fun saveSession(session: Session) {
        context.sessionDataStore.edit { preferences ->
            preferences[tokenKey] = session.token
            preferences[userIdKey] = session.user.id
            preferences[nameKey] = session.user.name
            preferences[emailKey] = session.user.email
            preferences[roleKey] = session.user.role.name
        }
    }

    override suspend fun clearSession() {
        context.sessionDataStore.edit { preferences ->
            preferences.remove(tokenKey)
            preferences.remove(userIdKey)
            preferences.remove(nameKey)
            preferences.remove(emailKey)
            preferences.remove(roleKey)
        }
    }

    override suspend fun getToken(): String? {
        return sessionFlow.first()?.token
    }

    override suspend fun saveBiometricSession(session: Session) {
        context.sessionDataStore.edit { preferences ->
            preferences[biometricTokenKey] = session.token
            preferences[biometricUserIdKey] = session.user.id
            preferences[biometricNameKey] = session.user.name
            preferences[biometricEmailKey] = session.user.email
            preferences[biometricRoleKey] = session.user.role.name
        }
    }

    override suspend fun getBiometricSession(): Session? {
        return context.sessionDataStore.data.map { preferences ->
            val token = preferences[biometricTokenKey] ?: return@map null
            val userId = preferences[biometricUserIdKey] ?: return@map null
            val role = runCatching {
                UserRole.valueOf(preferences[biometricRoleKey].orEmpty())
            }.getOrDefault(UserRole.READER)

            Session(
                token = token,
                user = User(
                    id = userId,
                    name = preferences[biometricNameKey].orEmpty(),
                    email = preferences[biometricEmailKey].orEmpty(),
                    role = role,
                ),
            )
        }.first()
    }
}
