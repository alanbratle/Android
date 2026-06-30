package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.repository.NoteRepository
import javax.inject.Inject

class GetNoteByIdUseCaseImpl @Inject constructor(
    private val repository: NoteRepository
) : GetNoteByIdUseCase {
    override suspend fun invoke(id: Int): Result<Note?> {
        return repository.getNoteById(id)
    }
}
