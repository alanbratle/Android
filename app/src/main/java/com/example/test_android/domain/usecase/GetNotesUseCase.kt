package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.model.SortType
import kotlinx.coroutines.flow.Flow

/**
 * Use case for retrieving notes with optional filtering and sorting.
 */
interface GetNotesUseCase {
    operator fun invoke(
        query: String = "",
        category: String? = null,
        sortType: SortType = SortType.DATE_DESC
    ): Flow<Result<List<Note>>>
}
