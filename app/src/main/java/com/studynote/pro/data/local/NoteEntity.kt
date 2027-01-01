package com.studynote.pro.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val subject: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)
