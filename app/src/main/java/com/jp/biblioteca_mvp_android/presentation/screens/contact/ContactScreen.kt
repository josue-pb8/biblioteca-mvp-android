package com.jp.biblioteca_mvp_android.presentation.screens.contact

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jp.biblioteca_mvp_android.R

@Composable
fun ContactScreen(
    onBack: () -> Unit,
    vm: ContactViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val emailAddress = stringResource(R.string.contact_email_address)
    val phoneNumber = stringResource(R.string.contact_phone_number)
    val noAppMessage = stringResource(R.string.contact_no_app)
    var intentError by remember { mutableStateOf<String?>(null) }

    fun openIntent(intent: Intent) {
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            intentError = noAppMessage
        }
    }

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

        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.contact_channels_hint),
            style = MaterialTheme.typography.bodyMedium,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    intentError = null
                    val intent = Intent(
                        Intent.ACTION_SENDTO,
                        Uri.parse("mailto:$emailAddress"),
                    ).apply {
                        putExtra(Intent.EXTRA_SUBJECT, state.subject)
                        putExtra(Intent.EXTRA_TEXT, state.message)
                    }
                    openIntent(intent)
                },
            ) {
                Text(stringResource(R.string.contact_send_email))
            }

            OutlinedButton(
                onClick = {
                    intentError = null
                    openIntent(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber")))
                },
            ) {
                Text(stringResource(R.string.contact_call))
            }

            OutlinedButton(
                onClick = {
                    intentError = null
                    val digits = phoneNumber.filter { character -> character.isDigit() }
                    openIntent(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits")))
                },
            ) {
                Text(stringResource(R.string.contact_whatsapp))
            }
        }

        intentError?.let { error ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
            )
        }

        TextButton(onClick = onBack) {
            Text("Volver")
        }
    }
}


