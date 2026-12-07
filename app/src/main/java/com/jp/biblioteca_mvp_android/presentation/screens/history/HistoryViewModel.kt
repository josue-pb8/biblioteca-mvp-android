package com.jp.biblioteca_mvp_android.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveLoanHistoryUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RefreshLoansUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val loans: List<Loan> = emptyList(),
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeLoanHistoryUseCase: ObserveLoanHistoryUseCase,
    private val refreshLoansUseCase: RefreshLoansUseCase,
) : ViewModel() {
    val uiState: StateFlow<HistoryUiState> = observeLoanHistoryUseCase()
        .map { loans -> HistoryUiState(loans = loans) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HistoryUiState(),
        )

    init {
        viewModelScope.launch {
            refreshLoansUseCase()
        }
    }
}
