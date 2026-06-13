package com.example.androidapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.androidapp.domain.model.Shift
import com.example.androidapp.domain.model.ShiftStatus

@Entity(tableName = "shifts")
data class ShiftEntity(
    @PrimaryKey val id: String,
    val userId: Long,
    val username: String,
    val openedAt: Long,
    val closedAt: Long?,
    val initialCash: Long,
    val countedCash: Long?,
    val expectedCash: Long?,
    val cashOpsTotal: Long?,
    val difference: Long?,
    val status: String,
) {
    fun toDomain() = Shift(
        id           = id,
        userId       = userId,
        username     = username,
        openedAt     = openedAt,
        closedAt     = closedAt,
        initialCash  = initialCash,
        countedCash  = countedCash,
        expectedCash = expectedCash,
        cashOpsTotal = cashOpsTotal,
        difference   = difference,
        status       = ShiftStatus.valueOf(status),
    )
}
