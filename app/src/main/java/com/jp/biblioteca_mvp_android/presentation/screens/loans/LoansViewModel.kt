package com.jp.biblioteca_mvp_android.presentation.screens.loans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import com.jp.biblioteca_mvp_android.domain.usecase.CancelReservationUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveLoansUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveReservationsUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RefreshLoansUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RenewLoanUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ReturnLoanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LoansUiState(
    val loans: List<Loan> = emptyList(),
    val reservations: List<Reservation> = emptyList(),
    val loading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

@HiltViewModel
class LoansViewModel @Inject constructor(
    observeLoansUseCase: ObserveLoansUseCase,
    observeReservationsUseCase: ObserveReservationsUseCase,
    private val refreshLoansUseCase: RefreshLoansUseCase,
    private val renewLoanUseCase: RenewLoanUseCase,
    private val returnLoanUseCase: ReturnLoanUseCase,
    private val cancelReservationUseCase: CancelReservationUseCase,
) : ViewModel() {
    private val loading = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LoansUiState> = combine(
        observeLoansUseCase(),
        observeReservationsUseCase(),
        combine(loading, error) { isLoading, currentError -> isLoading to currentError },
        message,
    ) { loans, reservations, status, currentMessage ->
        LoansUiState(
            loans = loans,
            reservations = reservations,
            loading = status.first,
            message = currentMessage,
            error = status.second,
        )
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = LoansUiState())

    init { refresh() }

    fun retry() = refresh()

    fun refresh() {
        viewModelScope.launch {
            loading.value = true
            refreshLoansUseCase()
                .onSuccess { error.value = null }
                .onFailure { throwable ->
                    error.value = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "No se pudieron cargar los préstamos"
                }
            loading.value = false
        }
    }

    fun renew(id: String) { action("Préstamo renovado") { renewLoanUseCase(id) } }
    fun returnLoan(id: String) { action("Devolución registrada") { returnLoanUseCase(id) } }
    fun cancelReservation(id: String) { action("Reserva cancelada") { cancelReservationUseCase(id) } }
    fun clearMessage() { message.value = null }

    private fun action(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            block().onSuccess { message.value = successMessage }
                .onFailure { e -> message.value = e.message ?: "Operación fallida" }
        }
    }
}
