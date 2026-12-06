package com.jp.biblioteca_mvp_android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import com.jp.biblioteca_mvp_android.domain.model.ReservationStatus

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val isbn: String,
    val synopsis: String,
    val availableCopies: Int,
    val totalCopies: Int,
)

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey
    val id: String,
    val bookId: String,
    val bookTitle: String,
    val userId: String,
    val loanDate: String,
    val dueDate: String,
    val returnDate: String?,
    val status: String,
    val renewable: Boolean,
)

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey
    val id: String,
    val bookId: String,
    val bookTitle: String,
    val userId: String,
    val status: String,
    val createdAt: String,
)

fun BookEntity.toDomain(): Book {
    return Book(
        id = id,
        title = title,
        author = author,
        category = category,
        isbn = isbn,
        synopsis = synopsis,
        availableCopies = availableCopies,
        totalCopies = totalCopies,
    )
}

fun Book.toEntity(): BookEntity {
    return BookEntity(
        id = id,
        title = title,
        author = author,
        category = category,
        isbn = isbn,
        synopsis = synopsis,
        availableCopies = availableCopies,
        totalCopies = totalCopies,
    )
}

fun LoanEntity.toDomain(): Loan {
    val loanStatus = runCatching {
        LoanStatus.valueOf(status)
    }.getOrDefault(LoanStatus.ACTIVE)

    return Loan(
        id = id,
        bookId = bookId,
        bookTitle = bookTitle,
        userId = userId,
        loanDate = loanDate,
        dueDate = dueDate,
        returnDate = returnDate,
        status = loanStatus,
        renewable = renewable,
    )
}

fun Loan.toEntity(): LoanEntity {
    return LoanEntity(
        id = id,
        bookId = bookId,
        bookTitle = bookTitle,
        userId = userId,
        loanDate = loanDate,
        dueDate = dueDate,
        returnDate = returnDate,
        status = status.name,
        renewable = renewable,
    )
}

fun ReservationEntity.toDomain(): Reservation {
    val reservationStatus = runCatching {
        ReservationStatus.valueOf(status)
    }.getOrDefault(ReservationStatus.PENDING)

    return Reservation(
        id = id,
        bookId = bookId,
        bookTitle = bookTitle,
        userId = userId,
        status = reservationStatus,
        createdAt = createdAt,
    )
}

fun Reservation.toEntity(): ReservationEntity {
    return ReservationEntity(
        id = id,
        bookId = bookId,
        bookTitle = bookTitle,
        userId = userId,
        status = status.name,
        createdAt = createdAt,
    )
}
