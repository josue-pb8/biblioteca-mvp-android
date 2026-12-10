package com.jp.biblioteca_mvp_android.presentation.screens.catalog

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.jp.biblioteca_mvp_android.R
import com.jp.biblioteca_mvp_android.presentation.components.EmptyState
import com.jp.biblioteca_mvp_android.presentation.components.ErrorState
import com.jp.biblioteca_mvp_android.presentation.components.LoadingState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.usecase.GetBookUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RequestLoanUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ReserveBookUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class BookDetailUiState(
    val book: Book? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
)

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getBookUseCase: GetBookUseCase,
    private val requestLoanUseCase: RequestLoanUseCase,
    private val reserveBookUseCase: ReserveBookUseCase,
) : ViewModel() {
    private val bookId: String = savedStateHandle.get<String>("bookId").orEmpty()
    private val _uiState = MutableStateFlow(BookDetailUiState())
    val uiState: StateFlow<BookDetailUiState> = _uiState

    init { load() }

    fun retry() = load()

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            getBookUseCase(bookId)
                .onSuccess { book ->
                    _uiState.value = _uiState.value.copy(book = book, loading = false)
                }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        error = throwable.message?.takeIf { it.isNotBlank() }
                            ?: "No se pudo cargar el libro",
                    )
                }
        }
    }

    fun requestLoan() {
        viewModelScope.launch {
            requestLoanUseCase(bookId)
                .onSuccess { _uiState.value = _uiState.value.copy(message = "Préstamo solicitado") }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        message = throwable.message?.takeIf { it.isNotBlank() }
                            ?: "No se pudo solicitar el préstamo",
                    )
                }
        }
    }

    fun reserve() {
        viewModelScope.launch {
            reserveBookUseCase(bookId)
                .onSuccess { _uiState.value = _uiState.value.copy(message = "Reserva registrada") }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        message = throwable.message?.takeIf { it.isNotBlank() }
                            ?: "No se pudo registrar la reserva",
                    )
                }
        }
    }
}

@Composable
fun BookDetailScreen(
    onBack: () -> Unit,
    canBorrow: Boolean = true,
    vm: BookDetailViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        TextButton(onClick = onBack) { Text("Volver") }

        val currentBook = state.book
        when {
            state.loading -> LoadingState()
            state.error != null -> ErrorState(
                message = state.error.orEmpty(),
                onRetry = vm::retry,
            )
            currentBook == null -> EmptyState(stringResource(R.string.state_empty_book))
            else -> {
                Text(text = currentBook.title, style = MaterialTheme.typography.headlineSmall)
                Text("Autor: ${currentBook.author}")
                Text("Categoría: ${currentBook.category}")
                Text("ISBN: ${currentBook.isbn}")
                Text("Disponibles: ${currentBook.availableCopies}/${currentBook.totalCopies}")
                Spacer(Modifier.height(12.dp))
                Text(currentBook.synopsis)
                Spacer(Modifier.height(16.dp))
                if (canBorrow) {
                    if (currentBook.availableCopies > 0) {
                        Button(onClick = vm::requestLoan) { Text("Solicitar préstamo") }
                    } else {
                        Button(onClick = vm::reserve) { Text("Reservar") }
                    }
                }
            }
        }

        state.message?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(message)
        }
    }
}

