package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.Result

/**
 * Use case for retrieving a single note by ID.
 */
interface GetNoteByIdUseCase {
    suspend operator fun invoke(id: Int): Result<Note?>
}
