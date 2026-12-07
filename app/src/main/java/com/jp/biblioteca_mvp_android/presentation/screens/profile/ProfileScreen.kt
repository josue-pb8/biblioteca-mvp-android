package com.jp.biblioteca_mvp_android.presentation.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.data.notifications.DeviceRegistrar
import com.jp.biblioteca_mvp_android.domain.provider.BiometricAuthenticator
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import com.jp.biblioteca_mvp_android.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    sessionRepository: SessionRepository,
    private val logoutUseCase: LogoutUseCase,
    private val biometricAuthenticator: BiometricAuthenticator,
    private val deviceRegistrar: DeviceRegistrar,
) : ViewModel() {
    val session = sessionRepository.sessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null,
    )

    private val _biometricMessage = MutableStateFlow<String?>(null)
    val biometricMessage: StateFlow<String?> = _biometricMessage

    fun canUseBiometrics(): Boolean = biometricAuthenticator.canAuthenticate()

    fun authenticate() {
        viewModelScope.launch {
            val result = biometricAuthenticator.authenticate()
            _biometricMessage.value = if (result.success) {
                "Identidad confirmada"
            } else {
                result.errorMessage
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching {
                deviceRegistrar.unregister()
            }
            logoutUseCase()
            onDone()
        }
    }
}

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    vm: ProfileViewModel = hiltViewModel(),
) {
    val session by vm.session.collectAsStateWithLifecycle()
    val biometricMessage by vm.biometricMessage.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        TextButton(onClick = onBack) { Text("Volver") }
        Text(text = "Perfil", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        session?.user?.let { user ->
            Text("Nombre: ${user.name}")
            Text("Correo: ${user.email}")
            Text("Rol: ${user.role}")
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { vm.authenticate() },
            enabled = vm.canUseBiometrics(),
        ) { Text("Verificar con biometría") }
        biometricMessage?.let { Text(it) }
        Spacer(Modifier.height(24.dp))
        Button(onClick = { vm.logout(onLoggedOut) }) { Text("Cerrar sesión") }
    }
}

