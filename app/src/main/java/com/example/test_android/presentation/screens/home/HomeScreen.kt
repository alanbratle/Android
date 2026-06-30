package com.example.test_android.presentation.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.test_android.R
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.SortType
import com.example.test_android.presentation.components.CategoryChips
import com.example.test_android.presentation.components.EmptyState
import com.example.test_android.presentation.components.NoteCard
import com.example.test_android.presentation.components.NoteSearchBar
import com.example.test_android.export.PdfExporter
import com.example.test_android.util.showToast
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToEdit: (Int?) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSortDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { showSortDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = stringResource(R.string.sort_by))
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Меню")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_pdf)) },
                                leadingIcon = { Icon(Icons.Default.PictureAsPdf, null) },
                                onClick = {
                                    showMenu = false
                                    scope.launch {
                                        val pdfExporter = PdfExporter(context)
                                        val result = pdfExporter.exportAllNotes(uiState.notes)
                                        result.onSuccess { uri ->
                                            context.showToast(context.getString(R.string.export_pdf_success, uri))
                                            pdfExporter.sharePdf(uri)
                                        }.onFailure {
                                            context.showToast(context.getString(R.string.export_pdf_error))
                                        }
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.share)) },
                                leadingIcon = { Icon(Icons.Default.Share, null) },
                                onClick = {
                                    showMenu = false
                                    val shareText = uiState.notes.joinToString("

") {
                                        "📌 ${it.title}
${it.content}"
                                    }
                                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(
                                        android.content.Intent.createChooser(intent, context.getString(R.string.share))
                                    )
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToEdit(null) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_note))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NoteSearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange
            )

            CategoryChips(
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = viewModel::onCategorySelected
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Счётчик заметок
            if (uiState.notes.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.notes_count, uiState.notes.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visible = uiState.isLoading,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.fillMaxSize().wrapContentSize()
                    )
                }

                if (uiState.notes.isEmpty() && !uiState.isLoading) {
                    EmptyState()
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(
                            items = uiState.notes,
                            key = { it.id }
                        ) { note ->
                            NoteCard(
                                note = note,
                                onClick = { onNavigateToDetail(note.id) },
                                onPinClick = {
                                    viewModel.togglePin(note)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (note.isPinned)
                                                context.getString(R.string.note_unpinned)
                                            else
                                                context.getString(R.string.note_pinned)
                                        )
                                    }
                                },
                                onDeleteClick = {
                                    viewModel.deleteNote(note)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = context.getString(R.string.note_deleted),
                                            actionLabel = context.getString(R.string.cancel)
                                        )
                                    }
                                },
                                onExportClick = {
                                    scope.launch {
                                        val pdfExporter = PdfExporter(context)
                                        val result = pdfExporter.exportSingleNote(note)
                                        result.onSuccess { uri ->
                                            context.showToast(context.getString(R.string.export_pdf_success, uri))
                                            pdfExporter.sharePdf(uri)
                                        }.onFailure {
                                            context.showToast(context.getString(R.string.export_pdf_error))
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSortDialog) {
        SortDialog(
            currentSort = uiState.sortType,
            onSortSelected = {
                viewModel.onSortTypeChange(it)
                showSortDialog = false
            },
            onDismiss = { showSortDialog = false }
        )
    }

    uiState.error?.let { error ->
        LaunchedEffect(error) {
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }
}

@Composable
private fun SortDialog(
    currentSort: SortType,
    onSortSelected: (SortType) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(
        SortType.DATE_DESC to stringResource(R.string.sort_date_new),
        SortType.DATE_ASC to stringResource(R.string.sort_date_old),
        SortType.TITLE_ASC to stringResource(R.string.sort_title_asc),
        SortType.TITLE_DESC to stringResource(R.string.sort_title_desc),
        SortType.PRIORITY to stringResource(R.string.sort_priority)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sort_by)) },
        text = {
            Column {
                options.forEach { (sortType, label) ->
                    TextButton(
                        onClick = { onSortSelected(sortType) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = label,
                            color = if (sortType == currentSort)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
