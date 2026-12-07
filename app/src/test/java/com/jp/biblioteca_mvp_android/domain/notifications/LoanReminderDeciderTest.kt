package com.jp.biblioteca_mvp_android.domain.notifications

import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoanReminderDeciderTest {
    private val today = LocalDate.of(2026, 12, 6)

    @Test
    fun `active loan due in two days needs a reminder`() {
        val loan = loan(dueDate = "2026-12-08")

        assertEquals(ReminderType.TWO_DAYS_BEFORE, LoanReminderDecider.decide(loan, today))
    }

    @Test
    fun `active loan due today needs a reminder`() {
        val loan = loan(dueDate = "2026-12-06")

        assertEquals(ReminderType.DUE_TODAY, LoanReminderDecider.decide(loan, today))
    }

    @Test
    fun `loan due tomorrow does not need a reminder`() {
        val loan = loan(dueDate = "2026-12-07")

        assertNull(LoanReminderDecider.decide(loan, today))
    }

    @Test
    fun `returned loan does not need a reminder`() {
        val loan = loan(
            dueDate = "2026-12-06",
            status = LoanStatus.RETURNED,
        )

        assertNull(LoanReminderDecider.decide(loan, today))
    }

    @Test
    fun `invalid due date does not need a reminder`() {
        val loan = loan(dueDate = "not-a-date")

        assertNull(LoanReminderDecider.decide(loan, today))
    }

    @Test
    fun `reminder key includes loan due date and type`() {
        val loan = loan(dueDate = "2026-12-08")

        assertEquals(
            "l1|2026-12-08|TWO_DAYS_BEFORE",
            LoanReminderDecider.reminderKey(loan, ReminderType.TWO_DAYS_BEFORE),
        )
    }

    private fun loan(
        dueDate: String,
        status: LoanStatus = LoanStatus.ACTIVE,
    ): Loan {
        return Loan(
            id = "l1",
            bookId = "b1",
            bookTitle = "Kotlin in Action",
            userId = "u1",
            loanDate = "2026-11-24",
            dueDate = dueDate,
            status = status,
        )
    }
}
