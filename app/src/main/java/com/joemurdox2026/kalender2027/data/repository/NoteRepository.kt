package com.joemurdox2026.kalender2027.data.repository

import com.joemurdox2026.kalender2027.data.local.NoteDao
import com.joemurdox2026.kalender2027.data.local.NoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class NoteRepository(
    private val noteDao: NoteDao
) {
    val notesByDateFlow: Flow<Map<String, String>> = noteDao.observeAll().map { list ->
        list.associate { it.date to it.content }
    }

    suspend fun saveNote(date: String, content: String) = withContext(Dispatchers.IO) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            noteDao.deleteByDate(date)
        } else {
            noteDao.upsert(
                NoteEntity(
                    date = date,
                    content = trimmed,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteNote(date: String) = withContext(Dispatchers.IO) {
        noteDao.deleteByDate(date)
    }
}
