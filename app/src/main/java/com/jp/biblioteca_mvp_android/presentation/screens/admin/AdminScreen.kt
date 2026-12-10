package com.jp.biblioteca_mvp_android.presentation.screens.admin

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jp.biblioteca_mvp_android.R
import com.jp.biblioteca_mvp_android.domain.model.Book
import com.jp.biblioteca_mvp_android.domain.model.Loan
import com.jp.biblioteca_mvp_android.domain.model.LoanStatus
import com.jp.biblioteca_mvp_android.presentation.components.ErrorState
import com.jp.biblioteca_mvp_android.presentation.components.LoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onOpenLoans: () -> Unit,
    onScan: () -> Unit,
    onOpenBook: (String) -> Unit,
    scannedIsbn: String,
    onScannedIsbnConsumed: () -> Unit,
    vm: AdminViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val dashboard by vm.dashboard.collectAsStateWithLifecycle()

    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Book?>(null) }
    var deleting by remember { mutableStateOf<Book?>(null) }
    var showHelp by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var scanNotFoundIsbn by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        vm.scanResult.collect { result ->
            when (result) {
                is AdminScanResult.Found -> onOpenBook(result.bookId)
                is AdminScanResult.NotFound -> scanNotFoundIsbn = result.isbn
            }
        }
    }

    LaunchedEffect(scannedIsbn) {
        if (scannedIsbn.isNotBlank()) {
            vm.onIsbnScanned(scannedIsbn)
            onScannedIsbnConsumed()
        }
    }

    LaunchedEffect(Unit) { vm.checkGps() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.admin_panel_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showNotifications = true }) {
                        BadgedBox(badge = { Badge { Text("3") } }) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = stringResource(R.string.admin_notifications_description),
                            )
                        }
                    }

                    IconButton(onClick = { showHelp = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = stringResource(R.string.admin_help_description),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creating = true },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                    )
                },
                text = { Text(stringResource(R.string.admin_add_book)) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
        ) {
            item(key = "header") {
                DashboardHeader(
                    dashboard = dashboard,
                    onCheckGps = vm::checkGps,
                )
            }

            dashboard.message?.let { message ->
                item(key = "dashboard-message") {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )

                            TextButton(onClick = vm::clearDashboardMessage) {
                                Text(stringResource(R.string.admin_close))
                            }
                        }
                    }
                }
            }

            item(key = "summary-title") {
                SectionTitle(stringResource(R.string.admin_summary_title))
            }

            item(key = "summary") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryCard(
                        value = dashboard.activeLoansCount.toString(),
                        label = stringResource(R.string.admin_summary_loans),
                        modifier = Modifier.weight(1f),
                    )
                    SummaryCard(
                        value = dashboard.dueTodayCount.toString(),
                        label = stringResource(R.string.admin_summary_due_today),
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryCard(
                        value = dashboard.reservationsCount.toString(),
                        label = stringResource(R.string.admin_summary_reservations),
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item(key = "actions-title") {
                SectionTitle(stringResource(R.string.admin_actions_title))
            }

            item(key = "actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionCard(
                            title = stringResource(R.string.admin_action_scan),
                            subtitle = stringResource(R.string.admin_action_scan_subtitle),
                            icon = Icons.Outlined.Search,
                            onClick = onScan,
                            modifier = Modifier.weight(1f),
                        )
                        ActionCard(
                            title = stringResource(R.string.admin_action_add),
                            subtitle = stringResource(R.string.admin_action_add_subtitle),
                            icon = Icons.Rounded.Add,
                            onClick = { creating = true },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionCard(
                            title = stringResource(R.string.admin_action_loans),
                            subtitle = stringResource(R.string.admin_action_loans_subtitle),
                            icon = Icons.Rounded.Refresh,
                            onClick = onOpenLoans,
                            modifier = Modifier.weight(1f),
                        )
                        ActionCard(
                            title = stringResource(R.string.admin_action_readers),
                            subtitle = stringResource(R.string.admin_coming_soon),
                            icon = Icons.Rounded.Person,
                            enabled = false,
                            onClick = {},
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "recent-title") {
                SectionTitle(stringResource(R.string.admin_recent_title))
            }

            if (dashboard.recentLoans.isEmpty()) {
                item(key = "recent-empty") {
                    Text(
                        text = stringResource(R.string.admin_no_movements),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(
                    items = dashboard.recentLoans,
                    key = { loan -> "recent-${loan.id}" },
                ) { loan ->
                    RecentLoanCard(
                        loan = loan,
                        onReturn = { vm.returnLoan(loan.id) },
                        onOpenBook = { onOpenBook(loan.bookId) },
                    )
                }
            }

            item(key = "inventory-title") {
                SectionTitle(stringResource(R.string.admin_inventory_title))
            }

            item(key = "inventory-search") {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = vm::onQueryChange,
                    label = { Text(stringResource(R.string.admin_search)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (state.loading) {
                item(key = "inventory-loading") {
                    LoadingState()
                }
            }

            state.error?.let { error ->
                item(key = "inventory-error") {
                    ErrorState(
                        message = error,
                        onRetry = vm::retry,
                    )
                }
            }

            state.message?.let { message ->
                item(key = "inventory-message") {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )

                            TextButton(onClick = vm::clearMessage) {
                                Text(stringResource(R.string.admin_close))
                            }
                        }
                    }
                }
            }

            if (state.books.isEmpty() && !state.loading && state.error == null) {
                item(key = "inventory-empty") {
                    Text(
                        text = stringResource(R.string.admin_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                    )
                }
            } else {
                items(
                    items = state.books,
                    key = { book -> book.id },
                ) { book ->
                    BookAdminCard(
                        book = book,
                        onEdit = { editing = book },
                        onDelete = { deleting = book },
                    )
                }
            }
        }
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text(stringResource(R.string.admin_help_title)) },
            text = { Text(stringResource(R.string.admin_help_message)) },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) {
                    Text(stringResource(R.string.admin_close))
                }
            },
        )
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text(stringResource(R.string.admin_notifications_title)) },
            text = { Text(stringResource(R.string.admin_notifications_message)) },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) {
                    Text(stringResource(R.string.admin_close))
                }
            },
        )
    }

    scanNotFoundIsbn?.let { isbn ->
        AlertDialog(
            onDismissRequest = { scanNotFoundIsbn = null },
            title = { Text(stringResource(R.string.admin_scan_not_found_title)) },
            text = { Text(stringResource(R.string.admin_scan_not_found_message, isbn)) },
            confirmButton = {
                TextButton(onClick = { scanNotFoundIsbn = null }) {
                    Text(stringResource(R.string.admin_close))
                }
            },
        )
    }

    if (creating) {
        BookEditorDialog(
            book = null,
            onDismiss = { creating = false },
            onSave = { book ->
                vm.saveBook(book, true)
                creating = false
            },
        )
    }

    editing?.let { book ->
        BookEditorDialog(
            book = book,
            onDismiss = { editing = null },
            onSave = { updatedBook ->
                vm.saveBook(updatedBook, false)
                editing = null
            },
        )
    }

    deleting?.let { book ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.admin_delete_title)) },
            text = { Text(stringResource(R.string.admin_delete_message, book.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteBook(book.id)
                        deleting = null
                    },
                ) {
                    Text(stringResource(R.string.admin_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) {
                    Text(stringResource(R.string.admin_cancel))
                }
            },
        )
    }
}

@Composable
private fun DashboardHeader(
    dashboard: AdminDashboardUiState,
    onCheckGps: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stringResource(
                    R.string.admin_greeting,
                    dashboard.userName.ifBlank { "bibliotecario" },
                ),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.admin_role_format, dashboard.roleLabel),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = dashboard.branch,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = if (dashboard.gpsActive) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = stringResource(
                            if (dashboard.gpsActive) {
                                R.string.admin_gps_active
                            } else {
                                R.string.admin_gps_inactive
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (dashboard.gpsActive) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                TextButton(onClick = onCheckGps) {
                    Text(stringResource(R.string.admin_gps_check))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun SummaryCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.clickable(enabled = enabled, onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RecentLoanCard(
    loan: Loan,
    onReturn: () -> Unit,
    onOpenBook: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = loan.bookTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = "Prestado: ${loan.loanDate} • Vence: ${loan.dueDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = loanStatusLabel(loan.status),
                    style = MaterialTheme.typography.labelLarge,
                    color = when (loan.status) {
                        LoanStatus.RETURNED -> MaterialTheme.colorScheme.secondary
                        LoanStatus.OVERDUE -> MaterialTheme.colorScheme.error
                        LoanStatus.ACTIVE -> MaterialTheme.colorScheme.primary
                    },
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (loan.status != LoanStatus.RETURNED) {
                    Button(onClick = onReturn) {
                        Text(stringResource(R.string.admin_mark_returned))
                    }
                }

                TextButton(onClick = onOpenBook) {
                    Text(stringResource(R.string.admin_view_detail))
                }
            }
        }
    }
}

private fun loanStatusLabel(status: LoanStatus): String {
    return when (status) {
        LoanStatus.ACTIVE -> "Activo"
        LoanStatus.OVERDUE -> "Vencido"
        LoanStatus.RETURNED -> "Devuelto"
    }
}

@Composable
private fun BookAdminCard(
    book: Book,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = "${book.author} • ${book.category}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = "ISBN: ${book.isbn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = stringResource(
                            R.string.admin_available_format,
                            book.availableCopies,
                            book.totalCopies,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(Modifier.width(8.dp))

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.admin_edit),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.admin_delete),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun BookEditorDialog(
    book: Book?,
    onDismiss: () -> Unit,
    onSave: (Book) -> Unit,
) {
    var title by remember {
        mutableStateOf(book?.title.orEmpty())
    }
    var author by remember {
        mutableStateOf(book?.author.orEmpty())
    }
    var category by remember {
        mutableStateOf(book?.category.orEmpty())
    }
    var isbn by remember {
        mutableStateOf(book?.isbn.orEmpty())
    }
    var synopsis by remember {
        mutableStateOf(book?.synopsis.orEmpty())
    }
    var availableCopies by remember {
        mutableStateOf((book?.availableCopies ?: 1).toString())
    }
    var totalCopies by remember {
        mutableStateOf((book?.totalCopies ?: 1).toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val total = totalCopies
                        .toIntOrNull()
                        ?.coerceAtLeast(0)
                        ?: 0
                    val available = availableCopies
                        .toIntOrNull()
                        ?.coerceIn(0, total)
                        ?: 0

                    onSave(
                        Book(
                            id = book?.id.orEmpty(),
                            title = title.trim(),
                            author = author.trim(),
                            category = category.trim(),
                            isbn = isbn.trim(),
                            synopsis = synopsis.trim(),
                            availableCopies = available,
                            totalCopies = total,
                        ),
                    )
                },
            ) {
                Text(stringResource(R.string.admin_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.admin_cancel))
            }
        },
        title = {
            Text(
                text = if (book == null) {
                    stringResource(R.string.admin_new_book)
                } else {
                    stringResource(R.string.admin_edit_book)
                },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { value ->
                        title = value
                    },
                    label = {
                        Text(stringResource(R.string.admin_book_title))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = author,
                    onValueChange = { value ->
                        author = value
                    },
                    label = {
                        Text(stringResource(R.string.admin_book_author))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = category,
                    onValueChange = { value ->
                        category = value
                    },
                    label = {
                        Text(stringResource(R.string.admin_book_category))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = isbn,
                    onValueChange = { value ->
                        isbn = value
                    },
                    label = {
                        Text(stringResource(R.string.admin_book_isbn))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { value ->
                        synopsis = value
                    },
                    label = {
                        Text(stringResource(R.string.admin_book_synopsis))
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = availableCopies,
                        onValueChange = { value ->
                            availableCopies = value
                        },
                        label = {
                            Text(stringResource(R.string.admin_book_available))
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )

                    OutlinedTextField(
                        value = totalCopies,
                        onValueChange = { value ->
                            totalCopies = value
                        },
                        label = {
                            Text(stringResource(R.string.admin_book_total))
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
    )
}
