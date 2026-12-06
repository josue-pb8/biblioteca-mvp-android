package com.jp.biblioteca_mvp_android.presentation.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.usecase.DeleteBookUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveBooksUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RefreshBooksUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.UpsertBookUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminUiState(
    val query: String = "",
    val books: List<Book> = emptyList(),
    val loading: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    observeBooksUseCase: ObserveBooksUseCase,
    private val refreshBooksUseCase: RefreshBooksUseCase,
    private val upsertBookUseCase: UpsertBookUseCase,
    private val deleteBookUseCase: DeleteBookUseCase,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val loading = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AdminUiState> = combine(
        query,
        query.flatMapLatest { currentQuery -> observeBooksUseCase(currentQuery) },
        loading,
        message,
    ) { currentQuery, books, isLoading, currentMessage ->
        AdminUiState(query = currentQuery, books = books, loading = isLoading, message = currentMessage)
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = AdminUiState())

    init { refresh() }

    fun onQueryChange(value: String) { query.value = value }
    fun clearMessage() { message.value = null }
    fun refresh() { viewModelScope.launch { loading.value = true; refreshBooksUseCase(); loading.value = false } }
    fun saveBook(book: Book, isNew: Boolean) { action(if (isNew) "Libro creado" else "Libro actualizado") { upsertBookUseCase(book, isNew) } }
    fun deleteBook(id: String) { action("Libro eliminado") { deleteBookUseCase(id) } }

    private fun action(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            loading.value = true
            block().onSuccess { message.value = successMessage }
                .onFailure { e -> message.value = e.message ?: "Operación fallida" }
            loading.value = false
        }
    }
}
