package com.jp.biblioteca_mvp_android.presentation.screens.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.ContactMessage
import com.jp.biblioteca_mvp_android.domain.usecase.SendContactMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactUiState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val sent: Boolean = false,
)

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val sendContactMessageUseCase: SendContactMessageUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState: StateFlow<ContactUiState> = _uiState

    fun onName(value: String) { _uiState.update { it.copy(name = value) } }
    fun onEmail(value: String) { _uiState.update { it.copy(email = value) } }
    fun onSubject(value: String) { _uiState.update { it.copy(subject = value) } }
    fun onMessage(value: String) { _uiState.update { it.copy(message = value) } }

    fun send() {
        val s = _uiState.value
        if (s.name.isBlank() || s.email.isBlank() || s.message.isBlank()) {
            _uiState.update { it.copy(error = "Completa los campos requeridos") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            val msg = ContactMessage(s.name.trim(), s.email.trim(), s.subject.trim(), s.message.trim())
            sendContactMessageUseCase(msg)
                .onSuccess { _uiState.update { it.copy(loading = false, sent = true) } }
                .onFailure { e -> _uiState.update { it.copy(loading = false, error = e.message ?: "No se pudo enviar") } }
        }
    }
}
