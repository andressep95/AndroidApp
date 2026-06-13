package com.example.androidapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.model.VehicleStatus
import com.example.androidapp.domain.model.VehicleType

@Entity(
    tableName = "vehicles",
    indices = [Index(value = ["license_plate", "status"])]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val license_plate: String,
    val vehicle_type: String,
    val entry_time: Long,
    val status: String,
    val spots: Int = 1,
) {
    fun toDomain() = Vehicle(
        id           = id,
        licensePlate = license_plate,
        vehicleType  = VehicleType.valueOf(vehicle_type),
        entryTime    = entry_time,
        status       = VehicleStatus.valueOf(status),
        spots        = spots,
    )
}
