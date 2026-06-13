package com.example.androidapp.domain.model

enum class PaymentMethod(val label: String) {
    CARD("Tarjeta"),
    CASH("Efectivo"),
}

enum class OperationStatus { COMPLETED, CANCELLED }

data class Operation(
    val id: Long = 0,
    val transactionId: String,
    val licensePlate: String,
    val vehicleType: VehicleType,
    val entryTime: Long,
    val exitTime: Long,
    val durationMinutes: Int,
    val totalAmount: Long,
    val paymentMethod: PaymentMethod,
    val status: OperationStatus,
    val sequenceNumber: String? = null,
    val synced: Boolean = false,
)
