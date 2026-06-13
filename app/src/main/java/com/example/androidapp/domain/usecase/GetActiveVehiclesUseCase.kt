package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow

class GetActiveVehiclesUseCase(private val repo: ParkingRepository) {
    operator fun invoke(): Flow<List<Vehicle>> = repo.getActiveVehicles()
}
