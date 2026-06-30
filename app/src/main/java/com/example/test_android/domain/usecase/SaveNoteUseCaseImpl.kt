package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.repository.NoteRepository
import javax.inject.Inject

class SaveNoteUseCaseImpl @Inject constructor(
    private val repository: NoteRepository
) : SaveNoteUseCase {
    override suspend fun invoke(note: Note): Result<Long> {
        if (note.isEmpty) {
            return Result.Error(IllegalArgumentException("Note cannot be empty"))
        }
        return repository.saveNote(note)
    }
}
