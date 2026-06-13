package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Shift
import com.example.androidapp.domain.repository.ShiftRepository
import kotlinx.coroutines.flow.Flow

class GetActiveShiftUseCase(private val shiftRepository: ShiftRepository) {
    operator fun invoke(): Flow<Shift?> = shiftRepository.getActiveShift()
    suspend fun once(): Shift? = shiftRepository.getActiveShiftOnce()
}
