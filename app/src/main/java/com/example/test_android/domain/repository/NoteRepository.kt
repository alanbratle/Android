package com.example.test_android.domain.repository

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.model.SortType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for Note operations.
 * Part of the domain layer - framework independent.
 */
interface NoteRepository {
    fun getNotes(
        query: String = "",
        category: NoteCategory? = null,
        sortType: SortType = SortType.DATE_DESC
    ): Flow<Result<List<Note>>>

    fun getPinnedNotes(): Flow<Result<List<Note>>>

    suspend fun getNoteById(id: Int): Result<Note?>

    suspend fun saveNote(note: Note): Result<Long>

    suspend fun deleteNote(note: Note): Result<Unit>

    suspend fun deleteNoteById(id: Int): Result<Unit>

    suspend fun deleteAllNotes(): Result<Unit>

    suspend fun getNotesCount(): Result<Int>
}
