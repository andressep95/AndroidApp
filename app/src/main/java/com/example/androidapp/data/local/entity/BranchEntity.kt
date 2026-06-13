package com.example.androidapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.androidapp.domain.model.Branch

@Entity(tableName = "branches")
data class BranchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val organizationId: Long,
    val name: String,
    val businessHours: String,
) {
    fun toDomain() = Branch(id, organizationId, name, businessHours)
}
