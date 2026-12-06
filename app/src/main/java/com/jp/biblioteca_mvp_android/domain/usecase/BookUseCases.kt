package com.jp.biblioteca_mvp_android.domain.usecase

import javax.inject.Inject

import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow

class ObserveBooksUseCase @Inject constructor(
    private val repository: BookRepository,
) {
    operator fun invoke(query: String = ""): Flow<List<Book>> {
        return repository.observeBooks(query)
    }
}

class RefreshBooksUseCase @Inject constructor(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.refreshBooks()
    }
}

class GetBookUseCase @Inject constructor(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(id: String): Result<Book> {
        return repository.getBook(id)
    }
}

class UpsertBookUseCase @Inject constructor(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(book: Book, isNew: Boolean): Result<Unit> {
        return if (isNew) {
            repository.createBook(book)
        } else {
            repository.updateBook(book)
        }
    }
}

class DeleteBookUseCase @Inject constructor(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(id: String): Result<Unit> {
        return repository.deleteBook(id)
    }
}

