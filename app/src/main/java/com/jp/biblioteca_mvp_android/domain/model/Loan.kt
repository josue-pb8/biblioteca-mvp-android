package com.jp.biblioteca_mvp_android.domain.model

enum class LoanStatus {
    ACTIVE,
    RETURNED,
    OVERDUE,
}

data class Loan(
    val id: String,
    val bookId: String,
    val bookTitle: String,
    val userId: String,
    val loanDate: String,
    val dueDate: String,
    val returnDate: String? = null,
    val status: LoanStatus,
    val renewable: Boolean = true,
)
