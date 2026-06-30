package com.example.test_android.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.model.SortType
import com.example.test_android.domain.usecase.DeleteNoteUseCase
import com.example.test_android.domain.usecase.GetNotesUseCase
import com.example.test_android.domain.usecase.SaveNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: NoteCategory? = null,
    val sortType: SortType = SortType.DATE_DESC,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getNotesUseCase: GetNotesUseCase,
    private val saveNoteUseCase: SaveNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    private fun loadNotes() {
        val state = _uiState.value
        getNotesUseCase(
            query = state.searchQuery,
            category = state.selectedCategory?.name,
            sortType = state.sortType
        )
            .onEach { result ->
                when (result) {
                    is Result.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Result.Success -> _uiState.update { 
                        it.copy(isLoading = false, notes = result.data, error = null) 
                    }
                    is Result.Error -> _uiState.update { 
                        it.copy(isLoading = false, error = result.exception.message) 
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadNotes()
    }

    fun onCategorySelected(category: NoteCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadNotes()
    }

    fun onSortTypeChange(sortType: SortType) {
        _uiState.update { it.copy(sortType = sortType) }
        loadNotes()
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            saveNoteUseCase(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            deleteNoteUseCase(note)
        }
    }
}
