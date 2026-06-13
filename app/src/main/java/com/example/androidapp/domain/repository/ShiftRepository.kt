package com.example.androidapp.domain.repository

import com.example.androidapp.domain.model.Shift
import kotlinx.coroutines.flow.Flow

interface ShiftRepository {
    fun getActiveShift(): Flow<Shift?>
    suspend fun getActiveShiftOnce(): Shift?
    suspend fun openShift(userId: Long, username: String, initialCash: Long): Shift
    suspend fun closeShift(shiftId: String, countedCash: Long): Shift
    suspend fun getCashOpsTotalSince(openedAt: Long): Long
}
