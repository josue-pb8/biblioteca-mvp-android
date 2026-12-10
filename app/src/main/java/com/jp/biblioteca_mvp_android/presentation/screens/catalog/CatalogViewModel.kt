package com.jp.biblioteca_mvp_android.presentation.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.model.UserRole
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveBooksUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RefreshBooksUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RequestLoanUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ReserveBookUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogUiState(
    val query: String = "",
    val books: List<Book> = emptyList(),
    val isLibrarian: Boolean = false,
    val loading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

sealed interface ScanResult {
    data class Found(val bookId: String) : ScanResult
    data class NotFound(val isbn: String) : ScanResult
}

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val observeBooksUseCase: ObserveBooksUseCase,
    private val refreshBooksUseCase: RefreshBooksUseCase,
    private val requestLoanUseCase: RequestLoanUseCase,
    private val reserveBookUseCase: ReserveBookUseCase,
    sessionRepository: SessionRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val message = MutableStateFlow<String?>(null)
    private val _scanResult = MutableSharedFlow<ScanResult>(extraBufferCapacity = 1)
    val scanResult: SharedFlow<ScanResult> = _scanResult

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CatalogUiState> = combine(
        query,
        query.flatMapLatest { currentQuery -> observeBooksUseCase(currentQuery) },
        sessionRepository.sessionFlow,
        combine(loading, error) { isLoading, currentError -> isLoading to currentError },
        message,
    ) { currentQuery, books, session, status, currentMessage ->
        CatalogUiState(
            query = currentQuery,
            books = books,
            isLibrarian = session?.user?.role == UserRole.LIBRARIAN,
            loading = status.first,
            message = currentMessage,
            error = status.second,
        )
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = CatalogUiState())

    init { refresh() }

    fun onQueryChange(value: String) { query.value = value }
    fun clearMessage() { message.value = null }
    fun showMessage(value: String) { message.value = value }
    fun retry() = refresh()

    fun refresh() {
        viewModelScope.launch {
            loading.value = true
            refreshBooksUseCase()
                .onSuccess { error.value = null }
                .onFailure { throwable ->
                    error.value = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "No se pudo cargar el catálogo"
                }
            loading.value = false
        }
    }
    fun requestLoan(bookId: String) { action("Préstamo solicitado") { requestLoanUseCase(bookId) } }
    fun reserve(bookId: String) { action("Reserva registrada") { reserveBookUseCase(bookId) } }

    fun onIsbnScanned(isbn: String) {
        val normalizedIsbn = isbn.trim()
        query.value = normalizedIsbn
        viewModelScope.launch {
            val match = observeBooksUseCase(normalizedIsbn)
                .first()
                .firstOrNull { book -> book.isbn.equals(normalizedIsbn, ignoreCase = true) }

            if (match != null) {
                _scanResult.emit(ScanResult.Found(match.id))
            } else {
                _scanResult.emit(ScanResult.NotFound(normalizedIsbn))
            }
        }
    }

    private fun action(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            loading.value = true
            block().onSuccess { message.value = successMessage }
                .onFailure { e ->
                    message.value = e.message?.takeIf { it.isNotBlank() } ?: "Operación fallida"
                }
            loading.value = false
        }
    }
}
