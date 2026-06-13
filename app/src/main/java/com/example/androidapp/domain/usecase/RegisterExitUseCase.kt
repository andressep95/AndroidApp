package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Operation
import com.example.androidapp.domain.model.PaymentMethod
import com.example.androidapp.domain.model.Pricing
import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.repository.ParkingRepository

class RegisterExitUseCase(private val repo: ParkingRepository) {
    suspend operator fun invoke(
        vehicle: Vehicle,
        paymentMethod: PaymentMethod,
        sequenceNumber: String? = null,
    ): Result<Operation> = runCatching {
        val now = System.currentTimeMillis()
        val amount = Pricing.calculateAmount(vehicle.entryTime, now)
        repo.registerExit(vehicle, paymentMethod, amount, sequenceNumber)
    }
}
