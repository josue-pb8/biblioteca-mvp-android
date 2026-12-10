package com.jp.biblioteca_mvp_android.presentation.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import com.jp.biblioteca_mvp_android.domain.model.Reservation
import com.jp.biblioteca_mvp_android.domain.model.ReservationStatus
import com.jp.biblioteca_mvp_android.domain.model.Session
import com.jp.biblioteca_mvp_android.domain.model.UserRole
import com.jp.biblioteca_mvp_android.domain.provider.LocationProvider
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import com.jp.biblioteca_mvp_android.domain.usecase.DeleteBookUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveBooksUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveLoansUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ObserveReservationsUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RefreshBooksUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.RefreshLoansUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.ReturnLoanUseCase
import com.jp.biblioteca_mvp_android.domain.usecase.UpsertBookUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminUiState(
    val query: String = "",
    val books: List<Book> = emptyList(),
    val loading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

data class AdminDashboardUiState(
    val userName: String = "",
    val roleLabel: String = "",
    val branch: String = "Sucursal Central",
    val gpsActive: Boolean = false,
    val activeLoansCount: Int = 0,
    val dueTodayCount: Int = 0,
    val reservationsCount: Int = 0,
    val recentLoans: List<Loan> = emptyList(),
    val message: String? = null,
)

sealed interface AdminScanResult {
    data class Found(val bookId: String, val title: String) : AdminScanResult
    data class NotFound(val isbn: String) : AdminScanResult
}

internal fun buildDashboardState(
    loans: List<Loan>,
    reservations: List<Reservation>,
    session: Session?,
    today: LocalDate,
    gpsActive: Boolean,
    message: String?,
): AdminDashboardUiState {
    val activeLoans = loans.filter { loan ->
        loan.status == LoanStatus.ACTIVE || loan.status == LoanStatus.OVERDUE
    }
    val dueToday = activeLoans.count { loan ->
        loan.dueDate == today.toString()
    }
    val pendingReservations = reservations.count { reservation ->
        reservation.status == ReservationStatus.PENDING || reservation.status == ReservationStatus.AVAILABLE
    }
    val roleLabel = when (session?.user?.role) {
        UserRole.LIBRARIAN -> "Bibliotecario"
        UserRole.READER -> "Lector"
        null -> "Invitado"
    }

    return AdminDashboardUiState(
        userName = session?.user?.name.orEmpty(),
        roleLabel = roleLabel,
        branch = "Sucursal Central",
        gpsActive = gpsActive,
        activeLoansCount = activeLoans.size,
        dueTodayCount = dueToday,
        reservationsCount = pendingReservations,
        recentLoans = loans.sortedByDescending { loan -> loan.loanDate }.take(5),
        message = message,
    )
}

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val observeBooksUseCase: ObserveBooksUseCase,
    private val refreshBooksUseCase: RefreshBooksUseCase,
    private val upsertBookUseCase: UpsertBookUseCase,
    private val deleteBookUseCase: DeleteBookUseCase,
    observeLoansUseCase: ObserveLoansUseCase,
    observeReservationsUseCase: ObserveReservationsUseCase,
    private val refreshLoansUseCase: RefreshLoansUseCase,
    private val returnLoanUseCase: ReturnLoanUseCase,
    sessionRepository: SessionRepository,
    private val locationProvider: LocationProvider,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val message = MutableStateFlow<String?>(null)
    private val gpsActive = MutableStateFlow(false)
    private val dashboardMessage = MutableStateFlow<String?>(null)
    private val _scanResult = MutableSharedFlow<AdminScanResult>(extraBufferCapacity = 1)
    val scanResult: SharedFlow<AdminScanResult> = _scanResult

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AdminUiState> = combine(
        query,
        query.flatMapLatest { currentQuery -> observeBooksUseCase(currentQuery) },
        combine(loading, error) { isLoading, currentError -> isLoading to currentError },
        message,
    ) { currentQuery, books, status, currentMessage ->
        AdminUiState(
            query = currentQuery,
            books = books,
            loading = status.first,
            message = currentMessage,
            error = status.second,
        )
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = AdminUiState())

    val dashboard: StateFlow<AdminDashboardUiState> = combine(
        observeLoansUseCase(),
        observeReservationsUseCase(),
        sessionRepository.sessionFlow,
        gpsActive,
        dashboardMessage,
    ) { loans, reservations, session, isGpsActive, currentMessage ->
        buildDashboardState(
            loans = loans,
            reservations = reservations,
            session = session,
            today = LocalDate.now(),
            gpsActive = isGpsActive,
            message = currentMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AdminDashboardUiState(),
    )

    init {
        refresh()
        refreshDashboard()
    }

    fun onQueryChange(value: String) { query.value = value }
    fun clearMessage() { message.value = null }
    fun clearDashboardMessage() { dashboardMessage.value = null }
    fun retry() = refresh()

    fun refresh() {
        viewModelScope.launch {
            loading.value = true
            refreshBooksUseCase()
                .onSuccess { error.value = null }
                .onFailure { throwable ->
                    error.value = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "No se pudo cargar el inventario"
                }
            loading.value = false
        }
    }

    fun saveBook(book: Book, isNew: Boolean) { action(if (isNew) "Libro creado" else "Libro actualizado") { upsertBookUseCase(book, isNew) } }
    fun deleteBook(id: String) { action("Libro eliminado") { deleteBookUseCase(id) } }

    fun refreshDashboard() {
        viewModelScope.launch {
            loading.value = true
            refreshLoansUseCase().onFailure { throwable ->
                dashboardMessage.value = throwable.message?.takeIf { it.isNotBlank() }
                    ?: "No se pudo cargar el panel"
            }
            loading.value = false
        }
    }

    fun returnLoan(id: String) {
        viewModelScope.launch {
            loading.value = true
            returnLoanUseCase(id)
                .onSuccess {
                    dashboardMessage.value = "Devolución registrada"
                    refreshLoansUseCase()
                }
                .onFailure { error ->
                    dashboardMessage.value = error.message?.takeIf { it.isNotBlank() }
                    ?: "No se pudo registrar la devolución"
                }
            loading.value = false
        }
    }

    fun checkGps() {
        viewModelScope.launch {
            gpsActive.value = locationProvider.currentLocation() != null
        }
    }

    fun onIsbnScanned(isbn: String) {
        val normalizedIsbn = isbn.trim()
        viewModelScope.launch {
            val match = observeBooksUseCase(normalizedIsbn)
                .first()
                .firstOrNull { book -> book.isbn.equals(normalizedIsbn, ignoreCase = true) }

            if (match != null) {
                _scanResult.emit(AdminScanResult.Found(match.id, match.title))
            } else {
                _scanResult.emit(AdminScanResult.NotFound(normalizedIsbn))
            }
        }
    }

    private fun action(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            loading.value = true
            block().onSuccess { message.value = successMessage }
                .onFailure { e ->
                    message.value = e.message?.takeIf { it.isNotBlank() } ?: "Operación fallida"
                }
            loading.value = false
        }
    }
}
