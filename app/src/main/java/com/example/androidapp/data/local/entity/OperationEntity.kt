package com.example.androidapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.androidapp.domain.model.Operation
import com.example.androidapp.domain.model.OperationStatus
import com.example.androidapp.domain.model.PaymentMethod
import com.example.androidapp.domain.model.VehicleType

@Entity(
    tableName = "operations",
    indices = [Index(value = ["license_plate"]), Index(value = ["exit_time"])]
)
data class OperationEntity(
    @PrimaryKey val transaction_id: String,
    val license_plate: String,
    val vehicle_type: String,
    val entry_time: Long,
    val exit_time: Long,
    val duration_minutes: Int,
    val total_amount: Long,
    val payment_method: String,
    val status: String,
    val sequence_number: String? = null,
    val synced: Boolean = false,
) {
    fun toDomain() = Operation(
        transactionId   = transaction_id,
        licensePlate    = license_plate,
        vehicleType     = VehicleType.valueOf(vehicle_type),
        entryTime       = entry_time,
        exitTime        = exit_time,
        durationMinutes = duration_minutes,
        totalAmount     = total_amount,
        paymentMethod   = PaymentMethod.valueOf(payment_method),
        status          = OperationStatus.valueOf(status),
        sequenceNumber  = sequence_number,
        synced          = synced,
    )
}
