package com.example.test_android.presentation.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.usecase.DeleteNoteUseCase
import com.example.test_android.domain.usecase.GetNoteByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DetailUiState {
    data object Loading : DetailUiState()
    data class Success(val note: Note) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState

    private var currentNote: Note? = null

    fun loadNote(id: Int) {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            when (val result = getNoteByIdUseCase(id)) {
                is Result.Success -> {
                    currentNote = result.data
                    _uiState.value = result.data?.let { DetailUiState.Success(it) }
                        ?: DetailUiState.Error("Заметка не найдена")
                }
                is Result.Error -> _uiState.value = DetailUiState.Error(
                    result.exception.message ?: "Ошибка загрузки"
                )
                else -> {}
            }
        }
    }

    fun deleteNote() {
        currentNote?.let { note ->
            viewModelScope.launch {
                deleteNoteUseCase(note)
            }
        }
    }
}
