package com.jp.biblioteca_mvp_android.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveLoanHistoryUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RefreshLoansUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val loans: List<Loan> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeLoanHistoryUseCase: ObserveLoanHistoryUseCase,
    private val refreshLoansUseCase: RefreshLoansUseCase,
) : ViewModel() {
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        observeLoanHistoryUseCase(),
        loading,
        error,
    ) { loans, isLoading, currentError ->
        HistoryUiState(loans = loans, loading = isLoading, error = currentError)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState(),
    )

    init {
        refresh()
    }

    fun retry() = refresh()

    fun refresh() {
        viewModelScope.launch {
            loading.value = true
            refreshLoansUseCase()
                .onSuccess { error.value = null }
                .onFailure { throwable ->
                    error.value = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "No se pudo cargar el historial"
                }
            loading.value = false
        }
    }
}
