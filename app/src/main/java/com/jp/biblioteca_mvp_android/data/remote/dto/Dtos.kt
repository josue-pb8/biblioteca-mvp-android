package com.jp.biblioteca_mvp_android.data.remote.dto

import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.model.ContactMessage
import com.jp.biblioteca_mvp_android.domain.model.Credentials
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import com.jp.biblioteca_mvp_android.domain.model.Registration
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import com.jp.biblioteca_mvp_android.domain.model.ReservationStatus
import com.jp.biblioteca_mvp_android.domain.model.Session
import com.jp.biblioteca_mvp_android.domain.model.User
import com.jp.biblioteca_mvp_android.domain.model.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
)

@Serializable
data class ContactRequestDto(
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
)

@Serializable
data class DeviceRequestDto(
    val token: String,
    val platform: String = "android",
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val user: UserDto,
)

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
)

@Serializable
data class BookDto(
    val id: String,
    val title: String,
    val author: String,
    val category: String = "",
    val isbn: String = "",
    val synopsis: String = "",
    @SerialName("available_copies")
    val availableCopies: Int = 0,
    @SerialName("total_copies")
    val totalCopies: Int = 0,
)

@Serializable
data class LoanDto(
    val id: String,
    @SerialName("book_id")
    val bookId: String,
    @SerialName("book_title")
    val bookTitle: String = "",
    @SerialName("user_id")
    val userId: String = "",
    @SerialName("loan_date")
    val loanDate: String = "",
    @SerialName("due_date")
    val dueDate: String = "",
    @SerialName("return_date")
    val returnDate: String? = null,
    val status: String = "ACTIVE",
    val renewable: Boolean = true,
)

@Serializable
data class ReservationDto(
    val id: String,
    @SerialName("book_id")
    val bookId: String,
    @SerialName("book_title")
    val bookTitle: String = "",
    @SerialName("user_id")
    val userId: String = "",
    val status: String = "PENDING",
    @SerialName("created_at")
    val createdAt: String = "",
)

fun Credentials.toDto(): LoginRequestDto {
    return LoginRequestDto(
        email = email,
        password = password,
    )
}

fun Registration.toDto(): RegisterRequestDto {
    return RegisterRequestDto(
        name = name,
        email = email,
        password = password,
    )
}

fun ContactMessage.toDto(): ContactRequestDto {
    return ContactRequestDto(
        name = name,
        email = email,
        subject = subject,
        message = message,
    )
}

fun UserDto.toDomain(): User {
    val userRole = runCatching {
        UserRole.valueOf(role.uppercase())
    }.getOrDefault(UserRole.READER)

    return User(
        id = id,
        name = name,
        email = email,
        role = userRole,
    )
}

fun AuthResponseDto.toDomain(): Session {
    return Session(
        token = token,
        user = user.toDomain(),
    )
}

fun BookDto.toDomain(): Book {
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

fun Book.toDto(): BookDto {
    return BookDto(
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

fun LoanDto.toDomain(): Loan {
    val loanStatus = runCatching {
        LoanStatus.valueOf(status.uppercase())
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

fun ReservationDto.toDomain(): Reservation {
    val reservationStatus = runCatching {
        ReservationStatus.valueOf(status.uppercase())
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
