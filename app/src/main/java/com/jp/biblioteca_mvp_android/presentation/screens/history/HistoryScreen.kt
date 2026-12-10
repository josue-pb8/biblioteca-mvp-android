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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jp.biblioteca_mvp_android.R
import com.jp.biblioteca_mvp_android.presentation.components.EmptyState
import com.jp.biblioteca_mvp_android.presentation.components.ErrorState
import com.jp.biblioteca_mvp_android.presentation.components.LoadingState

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

        if (state.loading) {
            item { LoadingState() }
        }

        state.error?.let { error ->
            item {
                ErrorState(
                    message = error,
                    onRetry = vm::retry,
                )
            }
        }

        if (!state.loading && state.error == null && state.loans.isEmpty()) {
            item { EmptyState(stringResource(R.string.state_empty_history)) }
        }

        if (state.loans.isNotEmpty()) {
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
