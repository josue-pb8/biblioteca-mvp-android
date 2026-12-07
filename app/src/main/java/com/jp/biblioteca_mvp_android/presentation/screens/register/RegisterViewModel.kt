package com.jp.biblioteca_mvp_android.presentation.screens.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.data.notifications.DeviceRegistrar
import com.jp.biblioteca_mvp_android.data.notifications.ReminderScheduler
import com.jp.biblioteca_mvp_android.domain.model.Registration
import com.jp.biblioteca_mvp_android.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val deviceRegistrar: DeviceRegistrar,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    fun onName(value: String) {
        _uiState.update { it.copy(name = value, error = null) }
    }

    fun onEmail(value: String) {
        _uiState.update { it.copy(email = value, error = null) }
    }

    fun onPassword(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun onConfirmPassword(value: String) {
        _uiState.update { it.copy(confirmPassword = value, error = null) }
    }

    fun register() {
        val currentState = _uiState.value
        if (currentState.name.isBlank() || currentState.email.isBlank() || currentState.password.length < 4) {
            _uiState.update { it.copy(error = "Completa nombre, correo y una contraseña válida") }
            return
        }
        if (currentState.password != currentState.confirmPassword) {
            _uiState.update { it.copy(error = "Las contraseñas no coinciden") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            val registration = Registration(
                name = currentState.name.trim(),
                email = currentState.email.trim(),
                password = currentState.password,
            )
            registerUseCase(registration)
                .onSuccess {
                    _uiState.update { it.copy(loading = false, success = true) }
                    runCatching {
                        deviceRegistrar.registerSavedToken()
                    }
                    reminderScheduler.runNow()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(loading = false, error = e.message ?: "Error al registrar") }
                }
        }
    }
}
