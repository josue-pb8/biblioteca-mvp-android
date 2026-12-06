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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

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

    LaunchedEffect(scannedIsbn) {
        if (scannedIsbn.isNotBlank()) {
            vm.onQueryChange(scannedIsbn)
            onScannedIsbnConsumed()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("CatÃ¡logo")
                },
                actions = {
                    if (state.isLibrarian) {
                        TextButton(onClick = onOpenAdmin) {
                            Text("Admin")
                        }
                    }

                    TextButton(onClick = onScan) {
                        Text("Escanear")
                    }

                    TextButton(onClick = onOpenLoans) {
                        Text("PrÃ©stamos")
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
                    Text("Buscar por tÃ­tulo, autor, categorÃ­a o ISBN")
                },
                modifier = Modifier.fillMaxWidth(),
            )

            state.message?.let { message ->
                Text(message)

                TextButton(onClick = vm::clearMessage) {
                    Text("Cerrar")
                }
            }

            LazyColumn(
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
                            Text("${book.author} â€¢ ${book.category}")
                            Text("Disponibles: ${book.availableCopies}/${book.totalCopies}")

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


