package com.example.androidapp.data.repository

import com.example.androidapp.data.local.dao.OperationDao
import com.example.androidapp.data.local.dao.ShiftDao
import com.example.androidapp.data.local.entity.ShiftEntity
import com.example.androidapp.domain.model.Shift
import com.example.androidapp.domain.repository.ShiftRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class ShiftRepositoryImpl(
    private val shiftDao: ShiftDao,
    private val operationDao: OperationDao,
) : ShiftRepository {

    override fun getActiveShift(): Flow<Shift?> =
        shiftDao.getActiveShift().map { it?.toDomain() }

    override suspend fun getActiveShiftOnce(): Shift? =
        shiftDao.getActiveShiftOnce()?.toDomain()

    override suspend fun openShift(userId: Long, username: String, initialCash: Long): Shift {
        val entity = ShiftEntity(
            id           = UUID.randomUUID().toString(),
            userId       = userId,
            username     = username,
            openedAt     = System.currentTimeMillis(),
            closedAt     = null,
            initialCash  = initialCash,
            countedCash  = null,
            expectedCash = null,
            cashOpsTotal = null,
            difference   = null,
            status       = "OPEN",
        )
        shiftDao.insert(entity)
        return entity.toDomain()
    }

    override suspend fun getCashOpsTotalSince(openedAt: Long): Long =
        operationDao.getCashTotalSince(openedAt)

    override suspend fun closeShift(shiftId: String, countedCash: Long): Shift {
        val existing = shiftDao.getActiveShiftOnce()
            ?: error("No hay turno activo para cerrar")

        val cashOpsTotal = operationDao.getCashTotalSince(existing.openedAt)
        val expectedCash = existing.initialCash + cashOpsTotal
        val difference   = countedCash - expectedCash
        val closedAt     = System.currentTimeMillis()

        shiftDao.updateClose(
            id           = shiftId,
            closedAt     = closedAt,
            countedCash  = countedCash,
            expectedCash = expectedCash,
            cashOpsTotal = cashOpsTotal,
            difference   = difference,
        )

        return existing.copy(
            closedAt     = closedAt,
            countedCash  = countedCash,
            expectedCash = expectedCash,
            cashOpsTotal = cashOpsTotal,
            difference   = difference,
            status       = "CLOSED",
        ).toDomain()
    }
}
