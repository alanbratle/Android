package com.example.test_android.presentation.screens.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.test_android.domain.model.NotePriority
import com.example.test_android.export.PdfExporter
import com.example.test_android.presentation.theme.PriorityHigh
import com.example.test_android.presentation.theme.PriorityLow
import com.example.test_android.presentation.theme.PriorityNormal
import com.example.test_android.presentation.theme.PriorityUrgent
import com.example.test_android.util.DateUtils
import com.example.test_android.util.showToast
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    noteId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(noteId) {
        viewModel.loadNote(noteId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cancel))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            val pdfExporter = PdfExporter(context)
                            (uiState as? DetailUiState.Success)?.note?.let { note ->
                                val result = pdfExporter.exportSingleNote(note)
                                result.onSuccess { uri ->
                                    context.showToast(context.getString(R.string.export_pdf_success, uri))
                                    pdfExporter.sharePdf(uri)
                                }.onFailure {
                                    context.showToast(context.getString(R.string.export_pdf_error))
                                }
                            }
                        }
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = stringResource(R.string.export_pdf))
                    }
                    IconButton(onClick = { onNavigateToEdit(noteId) }) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit_note))
                    }
                    IconButton(onClick = {
                        viewModel.deleteNote()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_note))
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is DetailUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
            is DetailUiState.Success -> {
                val note = state.note
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Чип приоритета
                    AssistChip(
                        onClick = { },
                        label = { Text(getPriorityName(note.priority)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = getPriorityColor(note.priority).copy(alpha = 0.15f),
                            labelColor = getPriorityColor(note.priority)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.created_at, DateUtils.formatFull(note.createdAt)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = stringResource(R.string.updated_at, DateUtils.formatFull(note.updatedAt)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    if (note.content.isNotBlank()) {
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.no_content),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
            is DetailUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    Text(
                        text = state.message,
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun getPriorityColor(priority: NotePriority) = when (priority) {
    NotePriority.LOW -> PriorityLow
    NotePriority.NORMAL -> PriorityNormal
    NotePriority.HIGH -> PriorityHigh
    NotePriority.URGENT -> PriorityUrgent
}

@Composable
private fun getPriorityName(priority: NotePriority): String {
    return when (priority) {
        NotePriority.LOW -> stringResource(R.string.priority_low)
        NotePriority.NORMAL -> stringResource(R.string.priority_normal)
        NotePriority.HIGH -> stringResource(R.string.priority_high)
        NotePriority.URGENT -> stringResource(R.string.priority_urgent)
    }
}
