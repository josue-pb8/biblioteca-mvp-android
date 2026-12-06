package com.jp.biblioteca_mvp_android.domain.usecase

import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.model.ContactMessage
import com.jp.biblioteca_mvp_android.domain.model.Credentials
import com.jp.biblioteca_mvp_android.domain.model.Registration
import com.jp.biblioteca_mvp_android.domain.model.Session
import com.jp.biblioteca_mvp_android.domain.model.User
import com.jp.biblioteca_mvp_android.domain.model.UserRole
import com.jp.biblioteca_mvp_android.domain.repository.AuthRepository
import com.jp.biblioteca_mvp_android.domain.repository.BookRepository
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCaseTest {
    private val demoSession = Session(
        token = "token",
        user = User(
            id = "u1",
            name = "Lector",
            email = "lector@test.com",
            role = UserRole.READER,
        ),
    )

    private val auth = FakeAuthRepository(demoSession)
    private val sessionStorage = FakeSessionRepository()

    @Test
    fun `login stores session on success`() = runTest {
        val result = LoginUseCase(auth, sessionStorage)(
            Credentials(
                email = "lector@test.com",
                password = "1234",
            ),
        )

        assertTrue(result.isSuccess)
        assertEquals(demoSession, sessionStorage.current)
    }

    @Test
    fun `login does not store session on failure`() = runTest {
        auth.shouldFail = true

        val result = LoginUseCase(auth, sessionStorage)(
            Credentials(
                email = "lector@test.com",
                password = "1234",
            ),
        )

        assertTrue(result.isFailure)
        assertNull(sessionStorage.current)
    }

    @Test
    fun `logout clears session`() = runTest {
        sessionStorage.saveSession(demoSession)

        LogoutUseCase(sessionStorage)()

        assertNull(sessionStorage.current)
    }

    @Test
    fun `upsert book calls create for new book`() = runTest {
        val books = FakeBookRepository()

        UpsertBookUseCase(books)(
            book = book(),
            isNew = true,
        )

        assertEquals(1, books.created)
        assertEquals(0, books.updated)
    }

    @Test
    fun `upsert book calls update for existing book`() = runTest {
        val books = FakeBookRepository()

        UpsertBookUseCase(books)(
            book = book(),
            isNew = false,
        )

        assertEquals(0, books.created)
        assertEquals(1, books.updated)
    }

    private fun book(): Book {
        return Book(
            id = "b1",
            title = "Clean Architecture",
            author = "Robert C. Martin",
            category = "Ingeniería",
            isbn = "9780134494166",
            synopsis = "Sinopsis",
            availableCopies = 1,
            totalCopies = 2,
        )
    }
}

private class FakeAuthRepository(
    private val session: Session,
) : AuthRepository {
    var shouldFail = false

    override suspend fun login(credentials: Credentials): Result<Session> {
        return if (shouldFail) {
            Result.failure(IllegalStateException("credenciales inválidas"))
        } else {
            Result.success(session)
        }
    }

    override suspend fun register(registration: Registration): Result<Session> {
        return Result.success(session)
    }

    override suspend fun sendContactMessage(message: ContactMessage): Result<Unit> {
        return Result.success(Unit)
    }
}

private class FakeSessionRepository : SessionRepository {
    private val state = MutableStateFlow<Session?>(null)
    override val sessionFlow: Flow<Session?> = state

    val current: Session?
        get() = state.value

    override suspend fun saveSession(session: Session) {
        state.value = session
    }

    override suspend fun clearSession() {
        state.value = null
    }

    override suspend fun getToken(): String? {
        return state.value?.token
    }
}

private class FakeBookRepository : BookRepository {
    var created = 0
    var updated = 0

    override fun observeBooks(query: String): Flow<List<Book>> {
        return MutableStateFlow(emptyList())
    }

    override suspend fun refreshBooks(): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun getBook(id: String): Result<Book> {
        return Result.failure(NoSuchElementException(id))
    }

    override suspend fun createBook(book: Book): Result<Unit> {
        created += 1
        return Result.success(Unit)
    }

    override suspend fun updateBook(book: Book): Result<Unit> {
        updated += 1
        return Result.success(Unit)
    }

    override suspend fun deleteBook(id: String): Result<Unit> {
        return Result.success(Unit)
    }
}
