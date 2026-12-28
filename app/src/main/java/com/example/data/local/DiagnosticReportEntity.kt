package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diagnostic_reports")
data class DiagnosticReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAtMillis: Long,
    val vehicleGenerationCode: String,
    val vehicleYear: String,
    val vin: String,
    val mileageKm: String,
    val connectionSummaryUk: String,
    /** Encoded as "CODE:STATUS|CODE:STATUS" */
    val dtcEntriesEncoded: String,
    val totalFaults: Int,
    val criticalFaults: Int,
    val batteryVoltage: Double?,
    val engineRpm: Int?,
    val coolantTempC: Int?,
    val notesUk: String
)
