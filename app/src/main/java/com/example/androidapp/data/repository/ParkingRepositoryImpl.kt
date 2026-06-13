package com.example.androidapp.data.repository

import com.example.androidapp.data.local.dao.OperationDao
import com.example.androidapp.data.local.dao.VehicleDao
import com.example.androidapp.data.local.entity.OperationEntity
import com.example.androidapp.data.local.entity.VehicleEntity
import com.example.androidapp.domain.model.Operation
import com.example.androidapp.domain.model.OperationStatus
import com.example.androidapp.domain.model.PaymentMethod
import com.example.androidapp.domain.model.Pricing
import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.model.VehicleStatus
import com.example.androidapp.domain.model.VehicleType
import com.example.androidapp.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.UUID

class ParkingRepositoryImpl(
    private val vehicleDao: VehicleDao,
    private val operationDao: OperationDao,
) : ParkingRepository {

    override suspend fun registerEntry(licensePlate: String, type: VehicleType, spots: Int): Vehicle {
        val now = System.currentTimeMillis()
        val entity = VehicleEntity(
            license_plate = licensePlate,
            vehicle_type  = type.name,
            entry_time    = now,
            status        = VehicleStatus.INSIDE.name,
            spots         = spots,
        )
        val id = vehicleDao.insert(entity)
        return entity.copy(id = id).toDomain()
    }

    override fun getActiveVehicles(): Flow<List<Vehicle>> =
        vehicleDao.getActive().map { list -> list.map { it.toDomain() } }

    override suspend fun findActiveVehicle(licensePlate: String): Vehicle? =
        vehicleDao.findActive(licensePlate)?.toDomain()

    override suspend fun registerExit(
        vehicle: Vehicle,
        paymentMethod: PaymentMethod,
        totalAmount: Long,
        sequenceNumber: String?,
    ): Operation {
        val now = System.currentTimeMillis()
        val minutes = Pricing.calculateMinutes(vehicle.entryTime, now)
        val entity = OperationEntity(
            transaction_id   = UUID.randomUUID().toString(),
            license_plate    = vehicle.licensePlate,
            vehicle_type     = vehicle.vehicleType.name,
            entry_time       = vehicle.entryTime,
            exit_time        = now,
            duration_minutes = minutes,
            total_amount     = totalAmount,
            payment_method   = paymentMethod.name,
            status           = OperationStatus.COMPLETED.name,
            sequence_number  = sequenceNumber,
        )
        operationDao.insert(entity)
        vehicleDao.markAsLeft(vehicle.id)
        return entity.toDomain()
    }

    override fun getDailyOperations(): Flow<List<Operation>> {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return operationDao.getFromDay(startOfDay)
            .map { list -> list.map { it.toDomain() } }
    }
}
