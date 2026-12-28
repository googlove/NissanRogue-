package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dtc_local_notes")
data class DtcNoteEntity(
    @PrimaryKey val dtcCode: String,
    val noteText: String,
    val isResolved: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
