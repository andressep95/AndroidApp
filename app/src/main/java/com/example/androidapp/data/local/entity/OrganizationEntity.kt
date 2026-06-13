package com.example.androidapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.androidapp.domain.model.Organization

@Entity(tableName = "organizations")
data class OrganizationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rut: String,
    val name: String,
    val address: String,
    val phone: String,
    val email: String,
) {
    fun toDomain() = Organization(id, rut, name, address, phone, email)
}
