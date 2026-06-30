package com.example.test_android.data.mapper

import com.example.test_android.data.local.NoteEntity
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.NotePriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class NoteMapperTest {

    @Test
    fun `toDomain converts entity correctly`() {
        val entity = NoteEntity(
            id = 1,
            title = "Test Title",
            content = "Test Content",
            category = "WORK",
            priority = "HIGH",
            isPinned = true,
            createdAt = 1000L,
            updatedAt = 2000L
        )

        val domain = NoteMapper.toDomain(entity)

        assertEquals(1, domain.id)
        assertEquals("Test Title", domain.title)
        assertEquals("Test Content", domain.content)
        assertEquals(NoteCategory.WORK, domain.category)
        assertEquals(NotePriority.HIGH, domain.priority)
        assertTrue(domain.isPinned)
        assertEquals(Date(1000L), domain.createdAt)
        assertEquals(Date(2000L), domain.updatedAt)
    }

    @Test
    fun `toEntity converts domain correctly`() {
        val domain = Note(
            id = 1,
            title = "Test Title",
            content = "Test Content",
            category = NoteCategory.PERSONAL,
            priority = NotePriority.URGENT,
            isPinned = false
        )

        val entity = NoteMapper.toEntity(domain)

        assertEquals(1, entity.id)
        assertEquals("Test Title", entity.title)
        assertEquals("Test Content", entity.content)
        assertEquals("PERSONAL", entity.category)
        assertEquals("URGENT", entity.priority)
        assertFalse(entity.isPinned)
    }

    @Test
    fun `toDomainList converts list correctly`() {
        val entities = listOf(
            NoteEntity(1, "Title 1", "Content 1"),
            NoteEntity(2, "Title 2", "Content 2")
        )

        val domains = NoteMapper.toDomainList(entities)

        assertEquals(2, domains.size)
        assertEquals("Title 1", domains[0].title)
        assertEquals("Title 2", domains[1].title)
    }

    @Test
    fun `toEntityList converts list correctly`() {
        val domains = listOf(
            Note(1, "Title 1", "Content 1"),
            Note(2, "Title 2", "Content 2")
        )

        val entities = NoteMapper.toEntityList(domains)

        assertEquals(2, entities.size)
        assertEquals("Title 1", entities[0].title)
    }

    @Test
    fun `round trip conversion preserves data`() {
        val original = Note(
            id = 42,
            title = "Original",
            content = "Original Content",
            category = NoteCategory.IDEAS,
            priority = NotePriority.LOW,
            isPinned = true
        )

        val entity = NoteMapper.toEntity(original)
        val restored = NoteMapper.toDomain(entity)

        assertEquals(original.id, restored.id)
        assertEquals(original.title, restored.title)
        assertEquals(original.content, restored.content)
        assertEquals(original.category, restored.category)
        assertEquals(original.priority, restored.priority)
        assertEquals(original.isPinned, restored.isPinned)
    }
}
