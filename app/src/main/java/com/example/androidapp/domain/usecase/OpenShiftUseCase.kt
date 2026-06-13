package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.model.Shift
import com.example.androidapp.domain.repository.ShiftRepository

class OpenShiftUseCase(private val shiftRepository: ShiftRepository) {
    suspend operator fun invoke(userId: Long, username: String, initialCash: Long): Result<Shift> {
        if (initialCash < 0) return Result.failure(IllegalArgumentException("El fondo inicial no puede ser negativo"))
        return runCatching { shiftRepository.openShift(userId, username, initialCash) }
    }
}
