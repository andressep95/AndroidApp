package com.example.androidapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.androidapp.data.local.entity.VehicleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehicle: VehicleEntity): Long

    @Query("SELECT * FROM vehicles WHERE status = 'INSIDE' ORDER BY entry_time DESC")
    fun getActive(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE license_plate = :plate AND status = 'INSIDE' LIMIT 1")
    suspend fun findActive(plate: String): VehicleEntity?

    @Query("UPDATE vehicles SET status = 'LEFT' WHERE id = :id")
    suspend fun markAsLeft(id: Long)
}
