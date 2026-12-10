package com.jp.biblioteca_mvp_android.presentation.screens.catalog

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    onOpenBook: (String) -> Unit,
    onOpenLoans: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenLocations: () -> Unit,
    onScan: () -> Unit,
    scannedIsbn: String,
    onScannedIsbnConsumed: () -> Unit,
    vm: CatalogViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.scanResult.collect { result ->
            when (result) {
                is ScanResult.Found -> onOpenBook(result.bookId)
                is ScanResult.NotFound -> vm.showMessage("No se encontró ningún libro con el código ${result.isbn}")
            }
        }
    }

    LaunchedEffect(scannedIsbn) {
        if (scannedIsbn.isNotBlank()) {
            vm.onIsbnScanned(scannedIsbn)
            onScannedIsbnConsumed()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Catálogo")
                },
                actions = {
                    if (state.isLibrarian) {
                        TextButton(onClick = onOpenAdmin) {
                            Text("Admin")
                        }
                    }

                    TextButton(onClick = onOpenLoans) {
                        Text("Préstamos")
                    }

                    TextButton(onClick = onOpenLocations) {
                        Text("Sedes")
                    }

                    TextButton(onClick = onOpenProfile) {
                        Text("Perfil")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                label = {
                    Text("Buscar por título, autor, categoría o ISBN")
                },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(
                onClick = onScan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                Text("Escanear código ISBN/QR")
            }

            state.message?.let { message ->
                Text(message)

                TextButton(onClick = vm::clearMessage) {
                    Text("Cerrar")
                }
            }

            if (state.loading) {
                LoadingState()
            }

            state.error?.let { error ->
                ErrorState(
                    message = error,
                    onRetry = vm::retry,
                )
            }

            if (!state.loading && state.error == null && state.books.isEmpty()) {
                EmptyState(
                    message = if (state.query.isBlank()) {
                        stringResource(R.string.state_empty_catalog)
                    } else {
                        stringResource(R.string.state_empty_search, state.query)
                    },
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = state.books,
                    key = { book ->
                        book.id
                    },
                ) { book ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onOpenBook(book.id)
                            },
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Text(book.title)
                            Text("${book.author} • ${book.category}")
                            Text("Disponibles: ${book.availableCopies}/${book.totalCopies}")

                            if (!state.isLibrarian) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (book.availableCopies > 0) {
                                        Button(
                                            onClick = {
                                                vm.requestLoan(book.id)
                                            },
                                        ) {
                                            Text("Prestar")
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                vm.reserve(book.id)
                                            },
                                        ) {
                                            Text("Reservar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


