package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.model.VehicleType
import com.example.androidapp.domain.repository.ParkingRepository

class RegisterEntryUseCase(private val repo: ParkingRepository) {
    suspend operator fun invoke(licensePlate: String, type: VehicleType, spots: Int): Result<Vehicle> = runCatching {
        require(licensePlate.isNotBlank()) { "Patente no encontrada" }
        require(spots in 1..10) { "Se deben de ocupar entre 1 a 10 puestos" }
        val plate = licensePlate.trim().uppercase()
        val existing = repo.findActiveVehicle(plate)
        require(existing == null) { "Vehículo $plate ya se encuentra registrado" }
        repo.registerEntry(plate, type, spots)
    }
}
