package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.Result

/**
 * Use case for saving (inserting or updating) a note.
 */
interface SaveNoteUseCase {
    suspend operator fun invoke(note: Note): Result<Long>
}
