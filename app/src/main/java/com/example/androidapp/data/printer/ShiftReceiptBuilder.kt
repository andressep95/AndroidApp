package com.example.androidapp.data.printer

import com.example.androidapp.domain.model.Shift
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object ShiftReceiptBuilder {

    fun build(shift: Shift): List<PrintLine> {
        val cashOpsTotal = shift.cashOpsTotal ?: 0L
        val expectedCash = shift.expectedCash ?: (shift.initialCash + cashOpsTotal)
        val countedCash  = shift.countedCash  ?: 0L
        val difference   = shift.difference   ?: (countedCash - expectedCash)
        val diffLabel    = when {
            difference > 0  -> "SOBRANTE"
            difference < 0  -> "FALTANTE"
            else            -> "CUADRADO"
        }

        return buildList {
            add(PrintLine.LineFeed)
            add(PrintLine.Text("CIERRE DE TURNO", Align.CENTER, bold = true, size = TextSize.LARGE))
            add(PrintLine.LineFeed)
            add(PrintLine.Text(formatDateTime(shift.closedAt ?: System.currentTimeMillis()), Align.CENTER))
            add(PrintLine.Divider)

            add(PrintLine.Text("Operador: ${shift.username}", Align.LEFT))
            add(PrintLine.Text("Apertura: ${formatDateTime(shift.openedAt)}", Align.LEFT))
            add(PrintLine.Text("Cierre:   ${formatDateTime(shift.closedAt ?: System.currentTimeMillis())}", Align.LEFT))
            add(PrintLine.Divider)

            add(PrintLine.Text("RESUMEN DE CAJA", Align.CENTER, bold = true))
            add(PrintLine.LineFeed)
            add(PrintLine.Text(row("Fondo Inicial",   formatPeso(shift.initialCash)), Align.LEFT))
            add(PrintLine.Text(row("Cobros Efectivo", formatPeso(cashOpsTotal)), Align.LEFT))
            add(PrintLine.Text(row("Total Esperado",  formatPeso(expectedCash)), Align.LEFT, bold = true))
            add(PrintLine.Divider)

            add(PrintLine.Text(row("Efectivo Contado", formatPeso(countedCash)), Align.LEFT))
            add(PrintLine.LineFeed)
            add(PrintLine.Text(row("Diferencia ($diffLabel)", formatPeso(abs(difference))), Align.LEFT, bold = true))
            add(PrintLine.Divider)

            add(PrintLine.Text("ID: ${shift.id.takeLast(8).uppercase()}", Align.CENTER))
            add(PrintLine.LineFeed)
            add(PrintLine.LineFeed)
            add(PrintLine.Cut)
        }
    }

    private fun row(label: String, value: String): String {
        val maxWidth = 32
        val padding = maxWidth - label.length - value.length
        return if (padding > 0) label + " ".repeat(padding) + value
        else "$label\n  $value"
    }

    private fun formatPeso(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(clLocale())
        return "$ ${nf.format(amount)}"
    }

    private fun formatDateTime(ts: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(ts))

    @Suppress("DEPRECATION")
    private fun clLocale(): Locale = Locale("es", "CL")
}
