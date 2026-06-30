package com.example.test_android.presentation.screens.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.NotePriority
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.usecase.GetNoteByIdUseCase
import com.example.test_android.domain.usecase.SaveNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class EditUiState(
    val title: String = "",
    val content: String = "",
    val category: NoteCategory = NoteCategory.GENERAL,
    val priority: NotePriority = NotePriority.NORMAL,
    val isPinned: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val showErrors: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class EditViewModel @Inject constructor(
    private val saveNoteUseCase: SaveNoteUseCase,
    private val getNoteByIdUseCase: GetNoteByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState

    private var noteId: Int = 0
    private var createdAt: Date = Date()

    fun loadNote(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = getNoteByIdUseCase(id)) {
                is Result.Success -> {
                    result.data?.let { note ->
                        noteId = note.id
                        createdAt = note.createdAt
                        _uiState.update {
                            it.copy(
                                title = note.title,
                                content = note.content,
                                category = note.category,
                                priority = note.priority,
                                isPinned = note.isPinned,
                                isLoading = false
                            )
                        }
                    }
                }
                is Result.Error -> _uiState.update { 
                    it.copy(isLoading = false, error = result.exception.message) 
                }
                else -> {}
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, showErrors = false) }
    }

    fun onContentChange(content: String) {
        _uiState.update { it.copy(content = content) }
    }

    fun onCategoryChange(category: NoteCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun onPriorityChange(priority: NotePriority) {
        _uiState.update { it.copy(priority = priority) }
    }

    fun onPinChange(isPinned: Boolean) {
        _uiState.update { it.copy(isPinned = isPinned) }
    }

    fun saveNote() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }

        val note = Note(
            id = noteId,
            title = state.title.trim(),
            content = state.content.trim(),
            category = state.category,
            priority = state.priority,
            isPinned = state.isPinned,
            createdAt = createdAt,
            updatedAt = Date()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (saveNoteUseCase(note)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, isSaved = true) }
                is Result.Error -> _uiState.update { 
                    it.copy(isLoading = false, error = "Ошибка сохранения") 
                }
                else -> {}
            }
        }
    }
}
