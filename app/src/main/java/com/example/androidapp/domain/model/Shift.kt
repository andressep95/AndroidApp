package com.example.androidapp.domain.model

data class Shift(
    val id: String,
    val userId: Long,
    val username: String,
    val openedAt: Long,
    val closedAt: Long?,
    val initialCash: Long,
    val countedCash: Long?,
    val expectedCash: Long?,
    val cashOpsTotal: Long?,
    val difference: Long?,
    val status: ShiftStatus,
)
