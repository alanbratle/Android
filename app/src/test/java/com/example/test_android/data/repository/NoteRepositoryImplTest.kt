package com.example.test_android.data.repository

import app.cash.turbine.test
import com.example.test_android.data.local.NoteDao
import com.example.test_android.data.local.NoteEntity
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.NotePriority
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.model.SortType
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NoteRepositoryImplTest {

    @MockK
    private lateinit var noteDao: NoteDao

    private lateinit var repository: NoteRepositoryImpl

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        repository = NoteRepositoryImpl(noteDao)
    }

    @Test
    fun `getNotes returns sorted notes`() = runTest {
        val entities = listOf(
            NoteEntity(1, "B", "Content", updatedAt = 2000L),
            NoteEntity(2, "A", "Content", updatedAt = 1000L)
        )
        every { noteDao.getAllNotes() } returns flowOf(entities)

        repository.getNotes("", null, SortType.TITLE_ASC).test {
            assertTrue(awaitItem() is Result.Loading)
            val success = awaitItem() as Result.Success
            assertEquals("A", success.data[0].title)
            assertEquals("B", success.data[1].title)
            awaitComplete()
        }
    }

    @Test
    fun `getNotes with search query calls searchNotes`() = runTest {
        every { noteDao.searchNotes("test") } returns flowOf(emptyList())

        repository.getNotes("test", null, SortType.DATE_DESC).test {
            awaitItem() // Loading
            awaitItem() // Success
            awaitComplete()
        }
        coVerify { noteDao.searchNotes("test") }
    }

    @Test
    fun `getNoteById returns note when found`() = runTest {
        val entity = NoteEntity(1, "Title", "Content")
        coEvery { noteDao.getNoteById(1) } returns entity

        val result = repository.getNoteById(1)

        assertTrue(result is Result.Success)
        assertEquals("Title", (result as Result.Success).data?.title)
    }

    @Test
    fun `getNoteById returns null when not found`() = runTest {
        coEvery { noteDao.getNoteById(999) } returns null

        val result = repository.getNoteById(999)

        assertTrue(result is Result.Success)
        assertNull((result as Result.Success).data)
    }

    @Test
    fun `saveNote returns id on success`() = runTest {
        val note = com.example.test_android.domain.model.Note(
            id = 0,
            title = "New Note",
            content = "Content",
            category = NoteCategory.GENERAL,
            priority = NotePriority.NORMAL
        )
        coEvery { noteDao.insertNote(any()) } returns 5L

        val result = repository.saveNote(note)

        assertTrue(result is Result.Success)
        assertEquals(5L, (result as Result.Success).data)
    }

    @Test
    fun `deleteNote deletes successfully`() = runTest {
        val note = com.example.test_android.domain.model.Note(
            id = 1,
            title = "To Delete",
            content = "Content"
        )
        coEvery { noteDao.deleteNote(any()) } returns Unit

        val result = repository.deleteNote(note)

        assertTrue(result is Result.Success)
        coVerify { noteDao.deleteNote(any()) }
    }

    @Test
    fun `getNotesCount returns count`() = runTest {
        coEvery { noteDao.getNotesCount() } returns 42

        val result = repository.getNotesCount()

        assertTrue(result is Result.Success)
        assertEquals(42, (result as Result.Success).data)
    }

    @Test
    fun `getNotes emits error on exception`() = runTest {
        every { noteDao.getAllNotes() } throws RuntimeException("Database error")

        repository.getNotes("", null, SortType.DATE_DESC).test {
            val error = awaitItem() as Result.Error
            assertEquals("Database error", error.exception.message)
            awaitComplete()
        }
    }
}
