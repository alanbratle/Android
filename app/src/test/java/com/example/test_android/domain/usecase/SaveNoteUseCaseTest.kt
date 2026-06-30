package com.example.test_android.domain.usecase

import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.NotePriority
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.repository.NoteRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SaveNoteUseCaseTest {

    @MockK
    private lateinit var repository: NoteRepository

    private lateinit var useCase: SaveNoteUseCaseImpl

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        useCase = SaveNoteUseCaseImpl(repository)
    }

    @Test
    fun `invoke with valid note saves successfully`() = runTest {
        val note = Note(
            id = 0,
            title = "Test Note",
            content = "Test Content",
            category = NoteCategory.GENERAL,
            priority = NotePriority.NORMAL
        )
        coEvery { repository.saveNote(note) } returns Result.Success(1L)

        val result = useCase(note)

        assertTrue(result is Result.Success)
        assertEquals(1L, (result as Result.Success).data)
        coVerify { repository.saveNote(note) }
    }

    @Test
    fun `invoke with empty note returns error`() = runTest {
        val note = Note(
            id = 0,
            title = "",
            content = "",
            category = NoteCategory.GENERAL
        )

        val result = useCase(note)

        assertTrue(result is Result.Error)
        assertEquals(
            "Note cannot be empty",
            (result as Result.Error).exception.message
        )
    }

    @Test
    fun `invoke with blank title returns error`() = runTest {
        val note = Note(
            id = 0,
            title = "   ",
            content = "Content",
            category = NoteCategory.GENERAL
        )

        val result = useCase(note)

        assertTrue(result is Result.Error)
    }
}
