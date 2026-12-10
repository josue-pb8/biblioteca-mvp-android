package com.jp.biblioteca_mvp_android.presentation.screens.loans

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jp.biblioteca_mvp_android.R
import com.jp.biblioteca_mvp_android.presentation.components.EmptyState
import com.jp.biblioteca_mvp_android.presentation.components.ErrorState
import com.jp.biblioteca_mvp_android.presentation.components.LoadingState

@Composable
fun LoansScreen(
    onBack: () -> Unit,
    onOpenHistory: () -> Unit,
    vm: LoansViewModel = hiltViewModel(),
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
                text = "Préstamos y reservas",
                style = MaterialTheme.typography.headlineSmall,
            )

            TextButton(onClick = onOpenHistory) {
                Text("Ver historial de préstamos")
            }
        }

        state.message?.let { message ->
            item {
                Text(message)

                TextButton(onClick = vm::clearMessage) {
                    Text("Cerrar")
                }
            }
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

        if (!state.loading && state.error == null && state.loans.isEmpty() && state.reservations.isEmpty()) {
            item { EmptyState(stringResource(R.string.state_empty_loans)) }
        }

        item {
            Text(
                text = "Préstamos activos",
                style = MaterialTheme.typography.titleMedium,
            )
        }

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
                    Text(loan.bookTitle)
                    Text("Estado: ${loan.status}")
                    Text("Vence: ${loan.dueDate}")

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (loan.renewable) {
                            Button(
                                onClick = {
                                    vm.renew(loan.id)
                                },
                            ) {
                                Text("Renovar")
                            }
                        }

                        Button(
                            onClick = {
                                vm.returnLoan(loan.id)
                            },
                        ) {
                            Text("Devolver")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Reservas",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        items(
            items = state.reservations,
            key = { reservation ->
                reservation.id
            },
        ) { reservation ->
            Card(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                ) {
                    Text(reservation.bookTitle)
                    Text("Estado: ${reservation.status}")

                    Button(
                        onClick = {
                            vm.cancelReservation(reservation.id)
                        },
                    ) {
                        Text("Cancelar reserva")
                    }
                }
            }
        }
    }
}


