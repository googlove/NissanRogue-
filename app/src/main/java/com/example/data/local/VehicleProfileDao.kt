package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleProfileDao {
    @Query("SELECT * FROM vehicle_profiles ORDER BY isActive DESC, updatedAtMillis DESC")
    fun observeAllVehicles(): Flow<List<VehicleProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleProfileEntity): Long

    @Query("UPDATE vehicle_profiles SET isActive = 0")
    suspend fun clearActiveFlags()

    @Query("UPDATE vehicle_profiles SET isActive = 1, updatedAtMillis = :now WHERE id = :id")
    suspend fun markActive(id: Long, now: Long)

    @Transaction
    suspend fun insertAndActivate(vehicle: VehicleProfileEntity): Long {
        clearActiveFlags()
        val id = insertVehicle(vehicle.copy(isActive = true, updatedAtMillis = System.currentTimeMillis()))
        return id
    }

    @Transaction
    suspend fun setActiveVehicle(id: Long) {
        clearActiveFlags()
        markActive(id, System.currentTimeMillis())
    }

    @Query("DELETE FROM vehicle_profiles WHERE id = :id")
    suspend fun deleteVehicle(id: Long)
}
