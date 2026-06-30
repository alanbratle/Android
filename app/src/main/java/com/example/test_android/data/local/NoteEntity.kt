package com.example.test_android.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity representing a note in the database.
 */
@Entity(
    tableName = "notes",
    indices = [
        Index(value = ["title"]),
        Index(value = ["category"]),
        Index(value = ["is_pinned", "updated_at"])
    ]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "content")
    val content: String,

    @ColumnInfo(name = "category", defaultValue = "GENERAL")
    val category: String = "GENERAL",

    @ColumnInfo(name = "priority", defaultValue = "NORMAL")
    val priority: String = "NORMAL",

    @ColumnInfo(name = "is_pinned", defaultValue = "0")
    val isPinned: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
