package com.example.androidapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.androidapp.data.local.entity.BranchEntity

@Dao
interface BranchDao {
    @Query("SELECT * FROM branches WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): BranchEntity?
}
