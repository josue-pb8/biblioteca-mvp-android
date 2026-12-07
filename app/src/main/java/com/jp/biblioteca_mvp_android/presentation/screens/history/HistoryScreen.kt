package com.jp.biblioteca_mvp_android.presentation.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    vm: HistoryViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            TextButton(onClick = onBack) {
                Text("Volver")
            }

            Text(
                text = "Historial de préstamos",
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        if (state.loans.isEmpty()) {
            item {
                Text("Aún no tienes préstamos devueltos.")
            }
        } else {
            items(
                items = state.loans,
                key = { loan ->
                    loan.id
                },
            ) { loan ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = loan.bookTitle,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text("Prestado: ${loan.loanDate}")
                        Text("Devuelto: ${loan.returnDate ?: "-"}")
                        Text("Estado: ${loan.status}")
                    }
                }
            }
        }
    }
}
