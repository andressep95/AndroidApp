package com.example.androidapp.domain.model

data class Session(
    val userId: Long,
    val username: String,
    val role: UserRole,
    val token: String,
    val branchId: Long,
)
