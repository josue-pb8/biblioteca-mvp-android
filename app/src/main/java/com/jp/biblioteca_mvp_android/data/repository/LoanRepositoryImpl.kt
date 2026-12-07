package com.jp.biblioteca_mvp_android.data.repository

import javax.inject.Inject
import javax.inject.Singleton

import com.jp.biblioteca_mvp_android.BuildConfig
import com.jp.biblioteca_mvp_android.data.local.BookDao
import com.jp.biblioteca_mvp_android.data.local.LoanDao
import com.jp.biblioteca_mvp_android.data.local.ReservationDao
import com.jp.biblioteca_mvp_android.data.local.toDomain
import com.jp.biblioteca_mvp_android.data.local.toEntity
import com.jp.biblioteca_mvp_android.data.remote.BiblioApiService
import com.jp.biblioteca_mvp_android.data.remote.dto.toDomain
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import com.jp.biblioteca_mvp_android.domain.repository.LoanRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class LoanRepositoryImpl @Inject constructor(
    private val api: BiblioApiService,
    private val loanDao: LoanDao,
    private val reservationDao: ReservationDao,
    private val bookDao: BookDao,
) : LoanRepository {
    override fun observeLoans(): Flow<List<Loan>> {
        return loanDao
            .observeLoans()
            .map { entities ->
                entities.map { entity ->
                    entity.toDomain()
                }
            }
    }

    override fun observeReservations(): Flow<List<Reservation>> {
        return reservationDao
            .observeReservations()
            .map { entities ->
                entities.map { entity ->
                    entity.toDomain()
                }
            }
    }

    override suspend fun refresh(): Result<Unit> {
        return runCatching {
            val loans = api.getLoans().map { loan ->
                loan.toDomain()
            }
            val reservations = api.getReservations().map { reservation ->
                reservation.toDomain()
            }

            loanDao.clear()
            loanDao.upsertAll(
                loans.map { loan ->
                    loan.toEntity()
                },
            )

            reservationDao.clear()
            reservationDao.upsertAll(
                reservations.map { reservation ->
                    reservation.toEntity()
                },
            )
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }

            val hasLocalData = loanDao.count() > 0 || reservationDao.count() > 0
            if (!hasLocalData) {
                loanDao.upsertAll(
                    FakeData.loans.map { loan ->
                        loan.toEntity()
                    },
                )
                reservationDao.upsertAll(
                    FakeData.reservations.map { reservation ->
                        reservation.toEntity()
                    },
                )
            }
        }
    }

    override suspend fun requestLoan(bookId: String): Result<Unit> {
        return remoteAction {
            api.requestLoan(
                mapOf("bookId" to bookId),
            )
        }
    }

    override suspend fun renewLoan(loanId: String): Result<Unit> {
        return remoteAction {
            api.renewLoan(loanId)
        }
    }

    override suspend fun returnLoan(loanId: String): Result<Unit> {
        val remote = runCatching {
            api.returnLoan(loanId)
        }

        if (remote.isSuccess) {
            refresh()
            return Result.success(Unit)
        }

        if (!BuildConfig.DEBUG) {
            return Result.failure(
                remote.exceptionOrNull() ?: IllegalStateException("No se pudo registrar la devolución"),
            )
        }

        return runCatching {
            val loan = loanDao.getLoan(loanId) ?: return@runCatching

            loanDao.upsert(
                loan.copy(
                    status = LoanStatus.RETURNED.name,
                    returnDate = LocalDate.now().toString(),
                    renewable = false,
                ),
            )

            bookDao.getBook(loan.bookId)?.let { book ->
                bookDao.upsert(
                    book.copy(
                        availableCopies = minOf(book.availableCopies + 1, book.totalCopies),
                    ),
                )
            }

            refresh()
            Unit
        }
    }

    override suspend fun reserveBook(bookId: String): Result<Unit> {
        return remoteAction {
            api.reserveBook(
                mapOf("bookId" to bookId),
            )
        }
    }

    override suspend fun cancelReservation(reservationId: String): Result<Unit> {
        return remoteAction {
            api.cancelReservation(reservationId)
        }
    }

    private suspend fun remoteAction(action: suspend () -> Unit): Result<Unit> {
        return runCatching {
            action()
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }
        }.also {
            refresh()
        }
    }
}

