package com.example.androidapp.domain.model

data class Branch(
    val id: Long,
    val organizationId: Long,
    val name: String,
    val businessHours: String,
)
