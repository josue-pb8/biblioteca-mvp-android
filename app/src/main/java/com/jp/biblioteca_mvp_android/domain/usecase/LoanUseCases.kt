package com.jp.biblioteca_mvp_android.domain.usecase

import javax.inject.Inject

import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import com.jp.biblioteca_mvp_android.domain.repository.LoanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveLoansUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    operator fun invoke(): Flow<List<Loan>> {
        return repository.observeLoans()
    }
}

class ObserveReservationsUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    operator fun invoke(): Flow<List<Reservation>> {
        return repository.observeReservations()
    }
}

class ObserveLoanHistoryUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    operator fun invoke(): Flow<List<Loan>> {
        return repository.observeLoans().map { loans ->
            loans
                .filter { loan -> loan.status == LoanStatus.RETURNED }
                .sortedByDescending { loan -> loan.returnDate ?: loan.loanDate }
        }
    }
}

class RefreshLoansUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.refresh()
    }
}

class RequestLoanUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    suspend operator fun invoke(bookId: String): Result<Unit> {
        return repository.requestLoan(bookId)
    }
}

class RenewLoanUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    suspend operator fun invoke(loanId: String): Result<Unit> {
        return repository.renewLoan(loanId)
    }
}

class ReturnLoanUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    suspend operator fun invoke(loanId: String): Result<Unit> {
        return repository.returnLoan(loanId)
    }
}

class ReserveBookUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    suspend operator fun invoke(bookId: String): Result<Unit> {
        return repository.reserveBook(bookId)
    }
}

class CancelReservationUseCase @Inject constructor(
    private val repository: LoanRepository,
) {
    suspend operator fun invoke(reservationId: String): Result<Unit> {
        return repository.cancelReservation(reservationId)
    }
}

