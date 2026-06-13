package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Operation
import com.example.androidapp.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow

class GetDailyHistoryUseCase(private val repo: ParkingRepository) {
    operator fun invoke(): Flow<List<Operation>> = repo.getDailyOperations()
}
