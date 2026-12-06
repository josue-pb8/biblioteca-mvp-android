package com.jp.biblioteca_mvp_android.domain.model

enum class ReservationStatus {
    PENDING,
    AVAILABLE,
    CANCELLED,
}

data class Reservation(
    val id: String,
    val bookId: String,
    val bookTitle: String,
    val userId: String,
    val status: ReservationStatus,
    val createdAt: String,
)
