package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicle_profiles")
data class VehicleProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nickname: String,
    val generationCode: String,
    val year: String,
    val vin: String,
    val mileageKm: String,
    val isActive: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
