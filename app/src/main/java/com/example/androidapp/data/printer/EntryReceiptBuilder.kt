package com.example.androidapp.data.printer

import com.example.androidapp.domain.model.Branch
import com.example.androidapp.domain.model.Organization
import com.example.androidapp.domain.model.Pricing
import com.example.androidapp.domain.model.VehicleType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object EntryReceiptBuilder {

    fun build(
        organization: Organization,
        branch: Branch,
        operatorName: String,
        licensePlate: String,
        vehicleType: VehicleType,
        entryTime: Long,
    ): List<PrintLine> = buildList {

        // ── Header ───────────────────────────────────────────────
        add(PrintLine.Text("TICKET ENTRADA", Align.CENTER, bold = true))
        add(PrintLine.Text(organization.name, Align.CENTER))
        add(PrintLine.Text("RUT: ${organization.rut}", Align.CENTER))
        add(PrintLine.Text(organization.address, Align.CENTER))
        add(PrintLine.Text("Tel: ${organization.phone}", Align.CENTER))
        add(PrintLine.Text(organization.email, Align.CENTER))

        // ── Operation data ────────────────────────────────────────
        add(PrintLine.LineFeed)
        add(PrintLine.Text("Operador: $operatorName", Align.LEFT))
        add(PrintLine.Text("Patente:  $licensePlate", Align.LEFT))
        add(PrintLine.Text("Tipo:     ${vehicleType.label}", Align.LEFT))
        add(PrintLine.Text("Entrada:  ${formatDateTime(entryTime)}", Align.LEFT))
        add(PrintLine.Text("Sucursal: ${branch.name}", Align.LEFT))

        // ── Pricing & hours ───────────────────────────────────────
        add(PrintLine.LineFeed)
        val rate = NumberFormat.getNumberInstance(clLocale()).format(Pricing.AMOUNT_PER_FRACTION)
        add(PrintLine.Text("Tarifa: \$ $rate c/${Pricing.MINUTES_PER_FRACTION} min", Align.CENTER))
        add(PrintLine.Text("Horario:", Align.CENTER))
        branch.businessHours.split("/").map { it.trim() }.forEach { segment ->
            add(PrintLine.Text(segment, Align.CENTER))
        }

        // ── Footer feed ───────────────────────────────────────────
        add(PrintLine.LineFeed)
        add(PrintLine.LineFeed)
        add(PrintLine.Cut)
    }

    private fun formatDateTime(ts: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(ts))

    @Suppress("DEPRECATION")
    private fun clLocale(): Locale = Locale("es", "CL")
}
