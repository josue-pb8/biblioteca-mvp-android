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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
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

    fun load() {
        viewModelScope.launch {
            getBookUseCase(bookId).onSuccess { book -> _uiState.value = BookDetailUiState(book = book) }
        }
    }

    fun requestLoan() {
        viewModelScope.launch {
            requestLoanUseCase(bookId).onSuccess { _uiState.value = _uiState.value.copy(message = "Préstamo solicitado") }
        }
    }

    fun reserve() {
        viewModelScope.launch {
            reserveBookUseCase(bookId).onSuccess { _uiState.value = _uiState.value.copy(message = "Reserva registrada") }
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
        state.book?.let { book ->
            Text(text = book.title, style = MaterialTheme.typography.headlineSmall)
            Text("Autor: ${book.author}")
            Text("Categoría: ${book.category}")
            Text("ISBN: ${book.isbn}")
            Text("Disponibles: ${book.availableCopies}/${book.totalCopies}")
            Spacer(Modifier.height(12.dp))
            Text(book.synopsis)
            Spacer(Modifier.height(16.dp))
            if (canBorrow) {
                if (book.availableCopies > 0) {
                    Button(onClick = vm::requestLoan) { Text("Solicitar préstamo") }
                } else {
                    Button(onClick = vm::reserve) { Text("Reservar") }
                }
            }
        }
        state.message?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(message)
        }
    }
}

