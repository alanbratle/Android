package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.Result

/**
 * Use case for deleting a single note.
 */
interface DeleteNoteUseCase {
    suspend operator fun invoke(note: Note): Result<Unit>
}
