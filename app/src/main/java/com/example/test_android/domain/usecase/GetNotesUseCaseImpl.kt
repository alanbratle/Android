package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.model.SortType
import com.example.test_android.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNotesUseCaseImpl @Inject constructor(
    private val repository: NoteRepository
) : GetNotesUseCase {
    override fun invoke(
        query: String,
        category: String?,
        sortType: SortType
    ): Flow<Result<List<Note>>> {
        val noteCategory = category?.let { NoteCategory.valueOf(it) }
        return repository.getNotes(query, noteCategory, sortType)
    }
}
