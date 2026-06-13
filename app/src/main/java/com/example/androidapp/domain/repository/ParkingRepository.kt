package com.example.androidapp.domain.repository

import com.example.androidapp.domain.model.Operation
import com.example.androidapp.domain.model.PaymentMethod
import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.model.VehicleType
import kotlinx.coroutines.flow.Flow

interface ParkingRepository {
    suspend fun registerEntry(licensePlate: String, type: VehicleType, spots: Int): Vehicle
    fun getActiveVehicles(): Flow<List<Vehicle>>
    suspend fun findActiveVehicle(licensePlate: String): Vehicle?
    suspend fun registerExit(
        vehicle: Vehicle,
        paymentMethod: PaymentMethod,
        totalAmount: Long,
        sequenceNumber: String?,
    ): Operation
    fun getDailyOperations(): Flow<List<Operation>>
}
