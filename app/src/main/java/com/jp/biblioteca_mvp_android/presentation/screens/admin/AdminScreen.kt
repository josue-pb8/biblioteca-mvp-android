package com.jp.biblioteca_mvp_android.presentation.screens.admin

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jp.biblioteca_mvp_android.R
import com.jp.biblioteca_mvp_android.domain.model.Book

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    vm: AdminViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var creating by remember {
        mutableStateOf(false)
    }
    var editing by remember {
        mutableStateOf<Book?>(null)
    }
    var deleting by remember {
        mutableStateOf<Book?>(null)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.admin_title))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = vm::refresh) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    creating = true
                },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                    )
                },
                text = {
                    Text(stringResource(R.string.admin_add_book))
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                label = {
                    Text(stringResource(R.string.admin_search))
                },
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

            state.message?.let { message ->
                Spacer(Modifier.height(12.dp))

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 14.dp,
                            vertical = 4.dp,
                        ),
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

            Spacer(Modifier.height(12.dp))

            if (state.books.isEmpty() && !state.loading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.admin_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = state.books,
                        key = { book ->
                            book.id
                        },
                    ) { book ->
                        BookAdminCard(
                            book = book,
                            onEdit = {
                                editing = book
                            },
                            onDelete = {
                                deleting = book
                            },
                        )
                    }
                }
            }
        }
    }

    if (creating) {
        BookEditorDialog(
            book = null,
            onDismiss = {
                creating = false
            },
            onSave = { book ->
                vm.saveBook(book, true)
                creating = false
            },
        )
    }

    editing?.let { book ->
        BookEditorDialog(
            book = book,
            onDismiss = {
                editing = null
            },
            onSave = { updatedBook ->
                vm.saveBook(updatedBook, false)
                editing = null
            },
        )
    }

    deleting?.let { book ->
        AlertDialog(
            onDismissRequest = {
                deleting = null
            },
            title = {
                Text(stringResource(R.string.admin_delete_title))
            },
            text = {
                Text(
                    stringResource(
                        R.string.admin_delete_message,
                        book.title,
                    ),
                )
            },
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
                TextButton(
                    onClick = {
                        deleting = null
                    },
                ) {
                    Text(stringResource(R.string.admin_cancel))
                }
            },
        )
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
                        text = "${book.author} â€¢ ${book.category}",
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


