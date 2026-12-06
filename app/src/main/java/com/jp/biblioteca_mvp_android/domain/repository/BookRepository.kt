package com.jp.biblioteca_mvp_android.domain.repository

import com.jp.biblioteca_mvp_android.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeBooks(query: String = ""): Flow<List<Book>>

    suspend fun refreshBooks(): Result<Unit>

    suspend fun getBook(id: String): Result<Book>

    suspend fun createBook(book: Book): Result<Unit>

    suspend fun updateBook(book: Book): Result<Unit>

    suspend fun deleteBook(id: String): Result<Unit>
}
