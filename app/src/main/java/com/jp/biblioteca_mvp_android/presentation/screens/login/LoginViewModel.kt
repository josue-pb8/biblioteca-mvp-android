package com.jp.biblioteca_mvp_android.presentation.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.data.notifications.DeviceRegistrar
import com.jp.biblioteca_mvp_android.data.notifications.ReminderScheduler
import com.jp.biblioteca_mvp_android.domain.model.Credentials
import com.jp.biblioteca_mvp_android.domain.provider.BiometricAuthenticator
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import com.jp.biblioteca_mvp_android.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
    val hasBiometricSession: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sessionRepository: SessionRepository,
    private val biometricAuthenticator: BiometricAuthenticator,
    private val deviceRegistrar: DeviceRegistrar,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    init {
        viewModelScope.launch {
            val hasSession = sessionRepository.getBiometricSession() != null
            _uiState.update { state ->
                state.copy(hasBiometricSession = hasSession)
            }
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update { state ->
            state.copy(
                email = value,
                error = null,
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { state ->
            state.copy(
                password = value,
                error = null,
            )
        }
    }

    fun canUseBiometrics(): Boolean = biometricAuthenticator.canAuthenticate()

    fun loginWithBiometrics() {
        if (!biometricAuthenticator.canAuthenticate()) {
            _uiState.update { state ->
                state.copy(error = "La biometría no está disponible en este dispositivo")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    loading = true,
                    error = null,
                )
            }

            val result = biometricAuthenticator.authenticate()
            if (!result.success) {
                _uiState.update { state ->
                    state.copy(
                        loading = false,
                        error = result.errorMessage ?: "No se pudo verificar la identidad",
                    )
                }
                return@launch
            }

            val session = sessionRepository.getBiometricSession()
            if (session == null) {
                _uiState.update { state ->
                    state.copy(
                        loading = false,
                        hasBiometricSession = false,
                        error = "Inicia sesión con tu correo una vez para habilitar la biometría",
                    )
                }
                return@launch
            }

            sessionRepository.saveSession(session)
            _uiState.update { state ->
                state.copy(
                    loading = false,
                    success = true,
                )
            }
            onSessionReady()
        }
    }

    fun login() {
        val currentState = _uiState.value

        if (currentState.email.isBlank() || currentState.password.isBlank()) {
            _uiState.update { state ->
                state.copy(
                    error = "Completa correo y contraseña",
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    loading = true,
                    error = null,
                )
            }

            val credentials = Credentials(
                email = currentState.email.trim(),
                password = currentState.password,
            )

            loginUseCase(credentials)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            loading = false,
                            success = true,
                        )
                    }
                    onSessionReady()
                }
                .onFailure { exception ->
                    _uiState.update { state ->
                        state.copy(
                            loading = false,
                            error = exception.message ?: "Error al iniciar sesión",
                        )
                    }
                }
        }
    }

    private suspend fun onSessionReady() {
        runCatching {
            deviceRegistrar.registerSavedToken()
        }
        reminderScheduler.runNow()
    }
}
