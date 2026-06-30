package com.example.test_android.presentation.screens.edit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.test_android.R
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.NotePriority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    noteId: Int?,
    onNavigateBack: () -> Unit,
    viewModel: EditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(noteId) {
        noteId?.let { viewModel.loadNote(it) }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (noteId == null) stringResource(R.string.add_note) else stringResource(R.string.edit_note)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cancel))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.saveNote() },
                        enabled = uiState.title.isNotBlank()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = stringResource(R.string.save))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text(stringResource(R.string.title_label) + " *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                isError = uiState.title.isBlank() && uiState.showErrors,
                supportingText = {
                    if (uiState.title.isBlank() && uiState.showErrors) {
                        Text(stringResource(R.string.title_required), color = MaterialTheme.colorScheme.error)
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.content,
                onValueChange = viewModel::onContentChange,
                label = { Text(stringResource(R.string.content_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 150.dp),
                minLines = 5,
                maxLines = 15
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.category_label),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                NoteCategory.entries.forEachIndexed { index, category ->
                    SegmentedButton(
                        selected = uiState.category == category,
                        onClick = { viewModel.onCategoryChange(category) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = NoteCategory.entries.size
                        )
                    ) {
                        Text(getCategoryName(category))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.priority_label),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotePriority.entries.forEach { priority ->
                    FilterChip(
                        selected = uiState.priority == priority,
                        onClick = { viewModel.onPriorityChange(priority) },
                        label = { Text(getPriorityName(priority)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.pin_label))
                Switch(
                    checked = uiState.isPinned,
                    onCheckedChange = viewModel::onPinChange
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.saveNote() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.title.isNotBlank()
            ) {
                Text(stringResource(R.string.save))
            }

            if (uiState.error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun getCategoryName(category: NoteCategory): String {
    return when (category) {
        NoteCategory.GENERAL -> stringResource(R.string.category_general)
        NoteCategory.WORK -> stringResource(R.string.category_work)
        NoteCategory.PERSONAL -> stringResource(R.string.category_personal)
        NoteCategory.IDEAS -> stringResource(R.string.category_ideas)
        NoteCategory.SHOPPING -> stringResource(R.string.category_shopping)
    }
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
