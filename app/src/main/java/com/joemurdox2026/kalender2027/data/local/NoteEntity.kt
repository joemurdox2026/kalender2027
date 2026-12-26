package com.joemurdox2026.kalender2027.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes_2027")
data class NoteEntity(
    @PrimaryKey
    val date: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)
