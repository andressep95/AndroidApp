package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Shift
import com.example.androidapp.domain.repository.ShiftRepository

class CloseShiftUseCase(private val shiftRepository: ShiftRepository) {
    suspend operator fun invoke(shiftId: String, countedCash: Long): Result<Shift> {
        if (countedCash < 0) return Result.failure(IllegalArgumentException("El efectivo contado no puede ser negativo"))
        return runCatching { shiftRepository.closeShift(shiftId, countedCash) }
    }
}
