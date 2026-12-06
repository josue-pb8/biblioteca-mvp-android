package com.jp.biblioteca_mvp_android.domain.repository

import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import kotlinx.coroutines.flow.Flow

interface LoanRepository {
    fun observeLoans(): Flow<List<Loan>>

    fun observeReservations(): Flow<List<Reservation>>

    suspend fun refresh(): Result<Unit>

    suspend fun requestLoan(bookId: String): Result<Unit>

    suspend fun renewLoan(loanId: String): Result<Unit>

    suspend fun returnLoan(loanId: String): Result<Unit>

    suspend fun reserveBook(bookId: String): Result<Unit>

    suspend fun cancelReservation(reservationId: String): Result<Unit>
}
