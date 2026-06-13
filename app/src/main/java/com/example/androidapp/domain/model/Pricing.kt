package com.example.androidapp.domain.model

import kotlin.math.ceil

object Pricing {
    const val AMOUNT_PER_FRACTION: Long = 1_000L
    const val MINUTES_PER_FRACTION: Int = 30

    fun calculateAmount(entryTime: Long, exitTime: Long): Long {
        val minutes = ((exitTime - entryTime) / 60_000).toInt().coerceAtLeast(1)
        val fractions = ceil(minutes.toDouble() / MINUTES_PER_FRACTION).toLong().coerceAtLeast(1L)
        return fractions * AMOUNT_PER_FRACTION
    }

    fun calculateMinutes(entryTime: Long, exitTime: Long): Int =
        ((exitTime - entryTime) / 60_000).toInt().coerceAtLeast(0)
}
