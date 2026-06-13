package com.example.androidapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.androidapp.data.local.entity.ShiftEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(shift: ShiftEntity)

    @Query("SELECT * FROM shifts WHERE status = 'OPEN' ORDER BY openedAt DESC LIMIT 1")
    fun getActiveShift(): Flow<ShiftEntity?>

    @Query("SELECT * FROM shifts WHERE status = 'OPEN' ORDER BY openedAt DESC LIMIT 1")
    suspend fun getActiveShiftOnce(): ShiftEntity?

    @Query("""
        UPDATE shifts SET
            closedAt    = :closedAt,
            countedCash = :countedCash,
            expectedCash = :expectedCash,
            cashOpsTotal = :cashOpsTotal,
            difference  = :difference,
            status      = 'CLOSED'
        WHERE id = :id
    """)
    suspend fun updateClose(
        id: String,
        closedAt: Long,
        countedCash: Long,
        expectedCash: Long,
        cashOpsTotal: Long,
        difference: Long,
    )
}
