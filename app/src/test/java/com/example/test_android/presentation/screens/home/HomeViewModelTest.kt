package com.example.test_android.presentation.screens.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.NotePriority
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.model.SortType
import com.example.test_android.domain.usecase.DeleteNoteUseCase
import com.example.test_android.domain.usecase.GetNotesUseCase
import com.example.test_android.domain.usecase.SaveNoteUseCase
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @MockK
    private lateinit var getNotesUseCase: GetNotesUseCase

    @MockK
    private lateinit var saveNoteUseCase: SaveNoteUseCase

    @MockK
    private lateinit var deleteNoteUseCase: DeleteNoteUseCase

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has empty notes`() = runTest {
        every { 
            getNotesUseCase.invoke("", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(emptyList()))

        viewModel = HomeViewModel(getNotesUseCase, saveNoteUseCase, deleteNoteUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(emptyList<Note>(), viewModel.uiState.value.notes)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `search query change triggers new load`() = runTest {
        val notes = listOf(
            Note(1, "Work", "Content", NoteCategory.WORK)
        )
        every { 
            getNotesUseCase.invoke("", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(emptyList()))
        every { 
            getNotesUseCase.invoke("Work", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(notes))

        viewModel = HomeViewModel(getNotesUseCase, saveNoteUseCase, deleteNoteUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onSearchQueryChange("Work")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.notes.size)
        assertEquals("Work", viewModel.uiState.value.notes[0].title)
    }

    @Test
    fun `category selection filters notes`() = runTest {
        val workNotes = listOf(
            Note(1, "Task", "Content", NoteCategory.WORK)
        )
        every { 
            getNotesUseCase.invoke("", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(emptyList()))
        every { 
            getNotesUseCase.invoke("", NoteCategory.WORK.name, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(workNotes))

        viewModel = HomeViewModel(getNotesUseCase, saveNoteUseCase, deleteNoteUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onCategorySelected(NoteCategory.WORK)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(NoteCategory.WORK, viewModel.uiState.value.selectedCategory)
        assertEquals(1, viewModel.uiState.value.notes.size)
    }

    @Test
    fun `toggle pin saves updated note`() = runTest {
        val note = Note(1, "Title", "Content", isPinned = false)
        coEvery { saveNoteUseCase(any()) } returns Result.Success(1L)
        every { 
            getNotesUseCase.invoke("", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(listOf(note)))

        viewModel = HomeViewModel(getNotesUseCase, saveNoteUseCase, deleteNoteUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.togglePin(note)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { 
            saveNoteUseCase(match { it.isPinned && it.id == 1 }) 
        }
    }

    @Test
    fun `delete note calls use case`() = runTest {
        val note = Note(1, "To Delete", "Content")
        coEvery { deleteNoteUseCase(note) } returns Result.Success(Unit)
        every { 
            getNotesUseCase.invoke("", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Success(listOf(note)))

        viewModel = HomeViewModel(getNotesUseCase, saveNoteUseCase, deleteNoteUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.deleteNote(note)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { deleteNoteUseCase(note) }
    }

    @Test
    fun `error state is set on failure`() = runTest {
        every { 
            getNotesUseCase.invoke("", null, SortType.DATE_DESC) 
        } returns flowOf(Result.Error(RuntimeException("Network error")))

        viewModel = HomeViewModel(getNotesUseCase, saveNoteUseCase, deleteNoteUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Network error", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
