package com.jp.biblioteca_mvp_android.presentation.screens.admin

import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import com.jp.biblioteca_mvp_android.domain.model.ReservationStatus
import com.jp.biblioteca_mvp_android.domain.model.Session
import com.jp.biblioteca_mvp_android.domain.model.User
import com.jp.biblioteca_mvp_android.domain.model.UserRole
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminDashboardTest {
    private val today = LocalDate.of(2026, 5, 15)
    private val librarianSession = Session(
        token = "token",
        user = User(
            id = "u1",
            name = "Ana",
            email = "admin@biblio.app",
            role = UserRole.LIBRARIAN,
        ),
    )

    @Test
    fun `dashboard summarizes loans reservations and session`() {
        val loans = listOf(
            loan("l1", LoanStatus.ACTIVE, dueDate = "2026-05-15", loanDate = "2026-05-01"),
            loan("l2", LoanStatus.OVERDUE, dueDate = "2026-05-10", loanDate = "2026-04-20"),
            loan("l3", LoanStatus.RETURNED, dueDate = "2026-05-15", loanDate = "2026-03-01", returnDate = "2026-04-01"),
        )
        val reservations = listOf(
            reservation("r1", ReservationStatus.PENDING),
            reservation("r2", ReservationStatus.AVAILABLE),
            reservation("r3", ReservationStatus.CANCELLED),
        )

        val state = buildDashboardState(loans, reservations, librarianSession, today, true, "ok")

        assertEquals(2, state.activeLoansCount)
        assertEquals(1, state.dueTodayCount)
        assertEquals(2, state.reservationsCount)
        assertEquals("Ana", state.userName)
        assertEquals("Bibliotecario", state.roleLabel)
        assertTrue(state.gpsActive)
        assertEquals(listOf("l1", "l2", "l3"), state.recentLoans.map { loan -> loan.id })
        assertEquals("ok", state.message)
    }

    @Test
    fun `dashboard limits recent loans to five`() {
        val loans = (1..7).map { index ->
            loan(
                id = "l$index",
                status = LoanStatus.ACTIVE,
                dueDate = "2026-05-20",
                loanDate = "2026-05-0$index",
            )
        }

        val state = buildDashboardState(loans, emptyList(), null, today, false, null)

        assertEquals(5, state.recentLoans.size)
        assertEquals("Invitado", state.roleLabel)
        assertEquals("", state.userName)
    }

    private fun loan(
        id: String,
        status: LoanStatus,
        dueDate: String,
        loanDate: String,
        returnDate: String? = null,
    ): Loan {
        return Loan(
            id = id,
            bookId = "b1",
            bookTitle = "Clean Architecture",
            userId = "u1",
            loanDate = loanDate,
            dueDate = dueDate,
            returnDate = returnDate,
            status = status,
        )
    }

    private fun reservation(id: String, status: ReservationStatus): Reservation {
        return Reservation(
            id = id,
            bookId = "b1",
            bookTitle = "Clean Architecture",
            userId = "u1",
            status = status,
            createdAt = "2026-05-01",
        )
    }
}
