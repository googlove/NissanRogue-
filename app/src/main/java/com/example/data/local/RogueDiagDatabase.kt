package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DiagnosticReportEntity::class,
        DtcNoteEntity::class,
        VehicleProfileEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RogueDiagDatabase : RoomDatabase() {
    abstract fun diagnosticReportDao(): DiagnosticReportDao
    abstract fun dtcNoteDao(): DtcNoteDao
    abstract fun vehicleProfileDao(): VehicleProfileDao

    companion object {
        @Volatile
        private var INSTANCE: RogueDiagDatabase? = null

        fun getInstance(context: Context): RogueDiagDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RogueDiagDatabase::class.java,
                    "roguediag.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
