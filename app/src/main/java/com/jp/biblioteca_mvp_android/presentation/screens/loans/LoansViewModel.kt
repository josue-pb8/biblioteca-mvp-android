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
    val message: String? = null,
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
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LoansUiState> = combine(
        observeLoansUseCase(),
        observeReservationsUseCase(),
        message,
    ) { loans, reservations, currentMessage ->
        LoansUiState(loans = loans, reservations = reservations, message = currentMessage)
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = LoansUiState())

    init { viewModelScope.launch { refreshLoansUseCase() } }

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
