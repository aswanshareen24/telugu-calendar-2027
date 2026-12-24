package com.example.data.local

import kotlinx.coroutines.flow.Flow

class CalendarNoteRepository(private val dao: CalendarNoteDao) {
    val allNotes: Flow<List<CalendarNoteEntity>> = dao.getAllNotes()

    suspend fun saveNote(dateKey: String, title: String, content: String) {
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        if (cleanTitle.isEmpty() && cleanContent.isEmpty()) {
            dao.deleteNote(dateKey)
        } else {
            dao.upsertNote(
                CalendarNoteEntity(
                    dateKey = dateKey,
                    title = cleanTitle,
                    content = cleanContent,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteNote(dateKey: String) {
        dao.deleteNote(dateKey)
    }
}
