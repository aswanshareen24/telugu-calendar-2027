package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_notes")
data class CalendarNoteEntity(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD
    val title: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)
