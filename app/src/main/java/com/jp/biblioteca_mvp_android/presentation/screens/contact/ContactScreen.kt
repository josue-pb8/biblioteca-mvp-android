package com.jp.biblioteca_mvp_android.presentation.screens.contact

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ContactScreen(
    onBack: () -> Unit,
    vm: ContactViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = "Contacto",
            style = MaterialTheme.typography.headlineMedium,
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.name,
            onValueChange = vm::onName,
            label = {
                Text("Nombre")
            },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.email,
            onValueChange = vm::onEmail,
            label = {
                Text("Correo")
            },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.subject,
            onValueChange = vm::onSubject,
            label = {
                Text("Asunto")
            },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.message,
            onValueChange = vm::onMessage,
            label = {
                Text("Mensaje")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
        )

        state.error?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (state.sent) {
            Text(
                text = "Mensaje enviado correctamente",
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = vm::send,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Enviar")
        }

        TextButton(onClick = onBack) {
            Text("Volver")
        }
    }
}


