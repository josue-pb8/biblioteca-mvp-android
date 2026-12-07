package com.jp.biblioteca_mvp_android.domain.notifications

import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ReminderType {
    TWO_DAYS_BEFORE,
    DUE_TODAY,
}

object LoanReminderDecider {
    fun decide(loan: Loan, today: LocalDate): ReminderType? {
        if (loan.status != LoanStatus.ACTIVE) {
            return null
        }

        val dueDate = runCatching { LocalDate.parse(loan.dueDate) }.getOrNull() ?: return null

        return when (ChronoUnit.DAYS.between(today, dueDate)) {
            2L -> ReminderType.TWO_DAYS_BEFORE
            0L -> ReminderType.DUE_TODAY
            else -> null
        }
    }

    fun reminderKey(loan: Loan, type: ReminderType): String {
        return reminderKey(loan.id, loan.dueDate, type)
    }

    fun reminderKey(loanId: String, dueDate: String, type: ReminderType): String {
        return "$loanId|$dueDate|${type.name}"
    }
}
