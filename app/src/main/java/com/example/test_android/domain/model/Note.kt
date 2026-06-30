package com.example.test_android.domain.model

import java.util.Date

/**
 * Domain model for a Note.
 * Clean Architecture: Domain layer is independent of frameworks.
 */
data class Note(
    val id: Int = 0,
    val title: String,
    val content: String,
    val category: NoteCategory = NoteCategory.GENERAL,
    val priority: NotePriority = NotePriority.NORMAL,
    val isPinned: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    val isEmpty: Boolean
        get() = title.isBlank() && content.isBlank()

    val preview: String
        get() = if (content.length > 100) content.take(100) + "..." else content
}

enum class NoteCategory {
    GENERAL, WORK, PERSONAL, IDEAS, SHOPPING
}

enum class NotePriority {
    LOW, NORMAL, HIGH, URGENT
}
