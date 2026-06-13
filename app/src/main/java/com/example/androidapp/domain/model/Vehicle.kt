package com.example.androidapp.domain.model

enum class VehicleStatus { INSIDE, LEFT }

data class Vehicle(
    val id: Long = 0,
    val licensePlate: String,
    val vehicleType: VehicleType,
    val entryTime: Long,
    val status: VehicleStatus,
    val spots: Int = 1,
)
