package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarNoteDao {
    @Query("SELECT * FROM calendar_notes ORDER BY dateKey ASC")
    fun getAllNotes(): Flow<List<CalendarNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: CalendarNoteEntity)

    @Query("DELETE FROM calendar_notes WHERE dateKey = :dateKey")
    suspend fun deleteNote(dateKey: String)
}
