package com.example.androidapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.androidapp.data.local.entity.OperationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OperationDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(operation: OperationEntity)

    @Query("SELECT * FROM operations WHERE exit_time >= :startOfDay ORDER BY exit_time DESC")
    fun getFromDay(startOfDay: Long): Flow<List<OperationEntity>>

    @Query("UPDATE operations SET synced = 1 WHERE transaction_id = :id")
    suspend fun markAsSynced(id: String)

    @Query("SELECT COUNT(*) FROM operations WHERE synced = 0")
    fun countPendingSync(): Flow<Int>

    @Query("SELECT COALESCE(SUM(total_amount), 0) FROM operations WHERE payment_method = 'CASH' AND exit_time >= :since")
    suspend fun getCashTotalSince(since: Long): Long
}
