package com.example.androidapp.domain.usecase

import com.example.androidapp.domain.repository.ShiftRepository

class GetCashOpsTotalUseCase(private val shiftRepository: ShiftRepository) {
    suspend operator fun invoke(openedAt: Long): Long =
        shiftRepository.getCashOpsTotalSince(openedAt)
}
