package com.jp.biblioteca_mvp_android.data.repository

import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import com.jp.biblioteca_mvp_android.domain.model.ReservationStatus
import com.jp.biblioteca_mvp_android.domain.model.Session
import com.jp.biblioteca_mvp_android.domain.model.User
import com.jp.biblioteca_mvp_android.domain.model.UserRole
import java.util.UUID

object FakeData {
    val demoSession = Session(
        token = "demo-token",
        user = User(
            id = "u1",
            name = "Lector Demo",
            email = "lector@biblio.app",
            role = UserRole.READER,
        ),
    )

    val librarianSession = Session(
        token = "demo-token-lib",
        user = User(
            id = "u2",
            name = "Bibliotecario",
            email = "admin@biblio.app",
            role = UserRole.LIBRARIAN,
        ),
    )

    val books = mutableListOf(
        Book(
            id = "b1",
            title = "Clean Architecture",
            author = "Robert C. Martin",
            category = "Ingeniería",
            isbn = "9780134494166",
            synopsis = "Guía para diseñar software mantenible.",
            availableCopies = 2,
            totalCopies = 3,
        ),
        Book(
            id = "b2",
            title = "Kotlin in Action",
            author = "Dmitry Jemerov",
            category = "Programación",
            isbn = "9781617293290",
            synopsis = "Kotlin práctico para desarrolladores.",
            availableCopies = 0,
            totalCopies = 2,
        ),
        Book(
            id = "b3",
            title = "El nombre del viento",
            author = "Patrick Rothfuss",
            category = "Fantasía",
            isbn = "9788401352836",
            synopsis = "La historia de Kvothe.",
            availableCopies = 1,
            totalCopies = 1,
        ),
    )

    val loans = mutableListOf(
        Loan(
            id = "l1",
            bookId = "b2",
            bookTitle = "Kotlin in Action",
            userId = "u1",
            loanDate = "2026-05-01",
            dueDate = "2026-05-15",
            returnDate = null,
            status = LoanStatus.ACTIVE,
            renewable = true,
        ),
        Loan(
            id = "l2",
            bookId = "b1",
            bookTitle = "Clean Architecture",
            userId = "u1",
            loanDate = "2026-03-01",
            dueDate = "2026-03-15",
            returnDate = "2026-03-12",
            status = LoanStatus.RETURNED,
            renewable = false,
        ),
        Loan(
            id = "l3",
            bookId = "b3",
            bookTitle = "El nombre del viento",
            userId = "u1",
            loanDate = "2026-01-10",
            dueDate = "2026-01-24",
            returnDate = "2026-01-20",
            status = LoanStatus.RETURNED,
            renewable = false,
        ),
    )

    val reservations = mutableListOf(
        Reservation(
            id = "r1",
            bookId = "b2",
            bookTitle = "Kotlin in Action",
            userId = "u1",
            status = ReservationStatus.PENDING,
            createdAt = "2026-05-05",
        ),
    )

    fun newId(prefix: String): String {
        return "$prefix-${UUID.randomUUID().toString().take(8)}"
    }
}
