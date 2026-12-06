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
            preferences.clear()
        }
    }

    override suspend fun getToken(): String? {
        return sessionFlow.first()?.token
    }
}
