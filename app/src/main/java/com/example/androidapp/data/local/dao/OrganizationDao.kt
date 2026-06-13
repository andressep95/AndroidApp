package com.example.androidapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.androidapp.data.local.entity.OrganizationEntity

@Dao
interface OrganizationDao {
    @Query("SELECT * FROM organizations WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): OrganizationEntity?
}
