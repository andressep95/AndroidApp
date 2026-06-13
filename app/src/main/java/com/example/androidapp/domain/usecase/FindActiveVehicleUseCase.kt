package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.repository.ParkingRepository

class FindActiveVehicleUseCase(private val repo: ParkingRepository) {
    suspend operator fun invoke(licensePlate: String): Vehicle? =
        repo.findActiveVehicle(licensePlate.trim().uppercase())
}
