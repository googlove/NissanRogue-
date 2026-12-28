package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DtcNoteDao {
    @Query("SELECT * FROM dtc_local_notes ORDER BY updatedAtMillis DESC")
    fun observeAllNotes(): Flow<List<DtcNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: DtcNoteEntity)

    @Query("DELETE FROM dtc_local_notes WHERE dtcCode = :code")
    suspend fun deleteNote(code: String)

    @Query("DELETE FROM dtc_local_notes")
    suspend fun deleteAllNotes()
}
