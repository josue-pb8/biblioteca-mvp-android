package com.jp.biblioteca_mvp_android.data.repository

import javax.inject.Inject
import javax.inject.Singleton

import com.jp.biblioteca_mvp_android.BuildConfig
import com.jp.biblioteca_mvp_android.data.local.BookDao
import com.jp.biblioteca_mvp_android.data.local.toDomain
import com.jp.biblioteca_mvp_android.data.local.toEntity
import com.jp.biblioteca_mvp_android.data.remote.BiblioApiService
import com.jp.biblioteca_mvp_android.data.remote.dto.toDomain
import com.jp.biblioteca_mvp_android.data.remote.dto.toDto
import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class BookRepositoryImpl @Inject constructor(
    private val api: BiblioApiService,
    private val bookDao: BookDao,
) : BookRepository {
    override fun observeBooks(query: String): Flow<List<Book>> {
        return bookDao
            .observeBooks(query)
            .map { entities ->
                entities.map { entity ->
                    entity.toDomain()
                }
            }
    }

    override suspend fun refreshBooks(): Result<Unit> {
        return runCatching {
            val remoteBooks = api.getBooks().map { book ->
                book.toDomain()
            }

            bookDao.clear()
            bookDao.upsertAll(
                remoteBooks.map { book ->
                    book.toEntity()
                },
            )
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }

            val firstBookId = FakeData.books.first().id
            if (bookDao.getBook(firstBookId) == null) {
                bookDao.upsertAll(
                    FakeData.books.map { book ->
                        book.toEntity()
                    },
                )
            }
        }
    }

    override suspend fun getBook(id: String): Result<Book> {
        return runCatching {
            api.getBook(id)
                .toDomain()
                .also { book ->
                    bookDao.upsert(book.toEntity())
                }
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }

            bookDao.getBook(id)?.toDomain()
                ?: FakeData.books.first { book ->
                    book.id == id
                }
        }
    }

    override suspend fun createBook(book: Book): Result<Unit> {
        return runCatching {
            api.createBook(book.toDto())
            bookDao.upsert(book.toEntity())
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }

            val bookId = if (book.id.isBlank()) {
                FakeData.newId("b")
            } else {
                book.id
            }

            bookDao.upsert(
                book.copy(id = bookId).toEntity(),
            )
        }
    }

    override suspend fun updateBook(book: Book): Result<Unit> {
        return runCatching {
            api.updateBook(book.id, book.toDto())
            bookDao.upsert(book.toEntity())
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }

            bookDao.upsert(book.toEntity())
        }
    }

    override suspend fun deleteBook(id: String): Result<Unit> {
        return runCatching {
            api.deleteBook(id)
            bookDao.delete(id)
        }.recoverCatching { error ->
            if (!BuildConfig.DEBUG) {
                throw error
            }

            bookDao.delete(id)
        }
    }
}

