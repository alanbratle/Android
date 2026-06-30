package com.example.test_android.domain.usecase

import app.cash.turbine.test
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.NotePriority
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.model.SortType
import com.example.test_android.domain.repository.NoteRepository
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Date

class GetNotesUseCaseTest {

    @MockK
    private lateinit var repository: NoteRepository

    private lateinit var useCase: GetNotesUseCaseImpl

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        useCase = GetNotesUseCaseImpl(repository)
    }

    @Test
    fun `invoke with empty query returns all notes`() = runTest {
        val notes = listOf(
            Note(1, "Title 1", "Content 1", NoteCategory.WORK, NotePriority.HIGH),
            Note(2, "Title 2", "Content 2", NoteCategory.PERSONAL, NotePriority.NORMAL)
        )
        every { 
            repository.getNotes("", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(notes))

        useCase("", null, SortType.DATE_DESC).test {
            assertTrue(awaitItem() is Result.Loading)
            val success = awaitItem() as Result.Success
            assertEquals(2, success.data.size)
            awaitComplete()
        }
    }

    @Test
    fun `invoke with search query filters notes`() = runTest {
        val notes = listOf(
            Note(1, "Work Task", "Important work", NoteCategory.WORK)
        )
        every { 
            repository.getNotes("Work", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(notes))

        useCase("Work", null, SortType.DATE_DESC).test {
            assertTrue(awaitItem() is Result.Loading)
            val success = awaitItem() as Result.Success
            assertEquals(1, success.data.size)
            assertEquals("Work Task", success.data[0].title)
            awaitComplete()
        }
    }

    @Test
    fun `invoke with category filters by category`() = runTest {
        val notes = listOf(
            Note(1, "Personal", "Content", NoteCategory.PERSONAL)
        )
        every { 
            repository.getNotes("", NoteCategory.PERSONAL.name, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(notes))

        useCase("", NoteCategory.PERSONAL.name, SortType.DATE_DESC).test {
            assertTrue(awaitItem() is Result.Loading)
            val success = awaitItem() as Result.Success
            assertEquals(NoteCategory.PERSONAL, success.data[0].category)
            awaitComplete()
        }
    }
}
