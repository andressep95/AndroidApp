package com.example.androidapp.presentation.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.toPesoFormat(): String {
    val nf = NumberFormat.getNumberInstance(Locale("es", "CL"))
    return "$ ${nf.format(this)}"
}

fun Long.toTimeFormat(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(this))

fun Long.toDateTimeFormat(): String =
    SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(this))

fun Int.toDurationFormat(): String {
    val h = this / 60
    val m = this % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}min"
        h > 0          -> "${h}h"
        else           -> "${m}min"
    }
}
