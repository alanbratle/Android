package com.example.test_android.data.mapper

import com.example.test_android.data.local.NoteEntity
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.model.NoteCategory
import com.example.test_android.domain.model.NotePriority
import java.util.Date

/**
 * Mapper between NoteEntity (data layer) and Note (domain layer).
 */
object NoteMapper {

    fun toDomain(entity: NoteEntity): Note = Note(
        id = entity.id,
        title = entity.title,
        content = entity.content,
        category = NoteCategory.valueOf(entity.category),
        priority = NotePriority.valueOf(entity.priority),
        isPinned = entity.isPinned,
        createdAt = Date(entity.createdAt),
        updatedAt = Date(entity.updatedAt)
    )

    fun toEntity(domain: Note): NoteEntity = NoteEntity(
        id = domain.id,
        title = domain.title.trim(),
        content = domain.content.trim(),
        category = domain.category.name,
        priority = domain.priority.name,
        isPinned = domain.isPinned,
        createdAt = domain.createdAt.time,
        updatedAt = domain.updatedAt.time
    )

    fun toDomainList(entities: List<NoteEntity>): List<Note> = 
        entities.map { toDomain(it) }

    fun toEntityList(domains: List<Note>): List<NoteEntity> = 
        domains.map { toEntity(it) }
}
