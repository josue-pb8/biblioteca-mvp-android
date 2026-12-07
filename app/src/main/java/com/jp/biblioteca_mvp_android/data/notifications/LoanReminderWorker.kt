package com.jp.biblioteca_mvp_android.data.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jp.biblioteca_mvp_android.data.local.ReminderPreferences
import com.jp.biblioteca_mvp_android.domain.notifications.LoanReminderDecider
import com.jp.biblioteca_mvp_android.domain.repository.LoanRepository
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import kotlinx.coroutines.flow.first

@HiltWorker
class LoanReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val sessionRepository: SessionRepository,
    private val loanRepository: LoanRepository,
    private val notificationHelper: NotificationHelper,
    private val reminderPreferences: ReminderPreferences,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        runCatching {
            checkReminders()
        }

        return Result.success()
    }

    private suspend fun checkReminders() {
        val session = sessionRepository.sessionFlow.first() ?: return

        runCatching {
            loanRepository.refresh()
        }

        val today = LocalDate.now()
        val loans = loanRepository.observeLoans().first()

        loans
            .filter { loan -> loan.userId == session.user.id }
            .forEach { loan ->
                val type = LoanReminderDecider.decide(loan, today) ?: return@forEach
                val key = LoanReminderDecider.reminderKey(loan, type)

                reminderPreferences.notifyOnce(key) {
                    notificationHelper.showLoanReminder(loan, type)
                }
            }
    }
}
