package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.repository.NoteRepository
import javax.inject.Inject

class DeleteNoteUseCaseImpl @Inject constructor(
    private val repository: NoteRepository
) : DeleteNoteUseCase {
    override suspend fun invoke(note: Note): Result<Unit> {
        return repository.deleteNote(note)
    }
}
