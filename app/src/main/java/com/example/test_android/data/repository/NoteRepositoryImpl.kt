package com.example.test_android.data.repository

import com.example.test_android.data.local.NoteDao
import com.example.test_android.data.local.NoteEntity
import com.example.test_android.data.mapper.NoteMapper
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.model.SortType
import com.example.test_android.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of NoteRepository using Room database.
 */
@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao
) : NoteRepository {

    override fun getNotes(
        query: String,
        category: NoteCategory?,
        sortType: SortType
    ): Flow<Result<List<Note>>> = flow {
        emit(Result.Loading)

        val flow = when {
            query.isNotBlank() -> noteDao.searchNotes(query)
            category != null -> noteDao.getNotesByCategory(category.name)
            else -> noteDao.getAllNotes()
        }

        flow
            .map { entities -> 
                val notes = NoteMapper.toDomainList(entities)
                val sorted = sortNotes(notes, sortType)
                Result.Success(sorted)
            }
            .catch { e -> emit(Result.Error(e)) }
            .collect { emit(it) }

    }.catch { e -> emit(Result.Error(e)) }

    override fun getPinnedNotes(): Flow<Result<List<Note>>> = flow {
        emit(Result.Loading)
        noteDao.getPinnedNotes()
            .map { entities -> Result.Success(NoteMapper.toDomainList(entities)) }
            .catch { e -> emit(Result.Error(e)) }
            .collect { emit(it) }
    }.catch { e -> emit(Result.Error(e)) }

    override suspend fun getNoteById(id: Int): Result<Note?> = try {
        val entity = noteDao.getNoteById(id)
        Result.Success(entity?.let { NoteMapper.toDomain(it) })
    } catch (e: Exception) {
        Result.Error(e)
    }

    override suspend fun saveNote(note: Note): Result<Long> = try {
        val entity = NoteMapper.toEntity(note)
        val id = noteDao.insertNote(entity)
        Result.Success(id)
    } catch (e: Exception) {
        Result.Error(e)
    }

    override suspend fun deleteNote(note: Note): Result<Unit> = try {
        val entity = NoteMapper.toEntity(note)
        noteDao.deleteNote(entity)
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e)
    }

    override suspend fun deleteNoteById(id: Int): Result<Unit> = try {
        noteDao.deleteNoteById(id)
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e)
    }

    override suspend fun deleteAllNotes(): Result<Unit> = try {
        noteDao.deleteAllNotes()
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(e)
    }

    override suspend fun getNotesCount(): Result<Int> = try {
        Result.Success(noteDao.getNotesCount())
    } catch (e: Exception) {
        Result.Error(e)
    }

    private fun sortNotes(notes: List<Note>, sortType: SortType): List<Note> {
        return when (sortType) {
            SortType.DATE_DESC -> notes.sortedWith(
                compareByDescending<Note> { it.isPinned }
                    .thenByDescending { it.updatedAt }
            )
            SortType.DATE_ASC -> notes.sortedWith(
                compareByDescending<Note> { it.isPinned }
                    .thenBy { it.updatedAt }
            )
            SortType.TITLE_ASC -> notes.sortedWith(
                compareByDescending<Note> { it.isPinned }
                    .thenBy { it.title.lowercase() }
            )
            SortType.TITLE_DESC -> notes.sortedWith(
                compareByDescending<Note> { it.isPinned }
                    .thenByDescending { it.title.lowercase() }
            )
            SortType.PRIORITY -> notes.sortedWith(
                compareByDescending<Note> { it.isPinned }
                    .thenByDescending { it.priority.ordinal }
            )
        }
    }
}
