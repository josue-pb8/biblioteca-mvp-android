package com.jp.biblioteca_mvp_android.data.remote

import com.jp.biblioteca_mvp_android.data.remote.dto.AuthResponseDto
import com.jp.biblioteca_mvp_android.data.remote.dto.BookDto
import com.jp.biblioteca_mvp_android.data.remote.dto.ContactRequestDto
import com.jp.biblioteca_mvp_android.data.remote.dto.DeviceRequestDto
import com.jp.biblioteca_mvp_android.data.remote.dto.LoanDto
import com.jp.biblioteca_mvp_android.data.remote.dto.LoginRequestDto
import com.jp.biblioteca_mvp_android.data.remote.dto.RegisterRequestDto
import com.jp.biblioteca_mvp_android.data.remote.dto.ReservationDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BiblioApiService {
    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequestDto,
    ): AuthResponseDto

    @POST("auth/register")
    suspend fun register(
        @Body body: RegisterRequestDto,
    ): AuthResponseDto

    @POST("contact")
    suspend fun sendContact(
        @Body body: ContactRequestDto,
    )

    @POST("devices")
    suspend fun registerDevice(
        @Body body: DeviceRequestDto,
    )

    @DELETE("devices")
    suspend fun unregisterDevice(
        @Query("token") token: String,
    )

    @GET("books")
    suspend fun getBooks(): List<BookDto>

    @GET("books/{id}")
    suspend fun getBook(
        @Path("id") id: String,
    ): BookDto

    @POST("books")
    suspend fun createBook(
        @Body body: BookDto,
    )

    @PUT("books/{id}")
    suspend fun updateBook(
        @Path("id") id: String,
        @Body body: BookDto,
    )

    @DELETE("books/{id}")
    suspend fun deleteBook(
        @Path("id") id: String,
    )

    @GET("loans")
    suspend fun getLoans(): List<LoanDto>

    @POST("loans")
    suspend fun requestLoan(
        @Body body: Map<String, String>,
    )

    @POST("loans/{id}/renew")
    suspend fun renewLoan(
        @Path("id") id: String,
    )

    @POST("loans/{id}/return")
    suspend fun returnLoan(
        @Path("id") id: String,
    )

    @GET("reservations")
    suspend fun getReservations(): List<ReservationDto>

    @POST("reservations")
    suspend fun reserveBook(
        @Body body: Map<String, String>,
    )

    @DELETE("reservations/{id}")
    suspend fun cancelReservation(
        @Path("id") id: String,
    )
}
