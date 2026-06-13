package com.example.androidapp.presentation.history

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidapp.domain.model.Operation
import com.example.androidapp.domain.model.OperationStatus
import com.example.androidapp.domain.model.PaymentMethod
import com.example.androidapp.domain.model.Pricing
import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.model.VehicleStatus
import com.example.androidapp.domain.model.VehicleType
import com.example.androidapp.presentation.components.StatCard
import com.example.androidapp.presentation.util.toDurationFormat
import com.example.androidapp.presentation.util.toPesoFormat
import com.example.androidapp.presentation.util.toTimeFormat
import com.example.androidapp.ui.theme.AndroidAppTheme
import androidx.compose.foundation.layout.WindowInsets

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val state by viewModel.state.collectAsState()
    HistoryContent(state)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryContent(state: HistoryUiState) {
    Scaffold(
        containerColor      = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        if (state.loading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier            = Modifier.fillMaxSize().padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            stickyHeader(key = "summary") {
                Surface(
                    color    = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier            = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 12.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatCard(
                            title          = "Recaudado",
                            content        = state.collectedAmount.toPesoFormat(),
                            modifier       = Modifier.weight(1f),
                            icon           = Icons.Outlined.AttachMoney,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor   = MaterialTheme.colorScheme.onSecondaryContainer,
                            labelColor     = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                        )
                        StatCard(
                            title          = "En patio",
                            content        = state.pendingAmount.toPesoFormat(),
                            modifier       = Modifier.weight(1f),
                            icon           = Icons.Outlined.Schedule,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor   = MaterialTheme.colorScheme.onTertiaryContainer,
                            labelColor     = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f),
                        )
                    }
                }
            }

            if (state.entries.isEmpty()) {
                item {
                    Column(
                        modifier            = Modifier.fillMaxWidth().padding(top = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector        = Icons.Outlined.Inbox,
                            contentDescription = null,
                            modifier           = Modifier.size(52.dp),
                            tint               = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        )
                        Text("Sin movimientos hoy", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Los vehículos registrados aparecerán aquí", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    }
                }
            } else {
                items(
                    items = state.entries,
                    key   = { entry ->
                        when (entry) {
                            is DayEntry.Active    -> "active_${entry.vehicle.id}"
                            is DayEntry.Completed -> "op_${entry.operation.transactionId}"
                        }
                    },
                ) { entry ->
                    DayEntryCard(entry = entry, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DayEntryCard(entry: DayEntry, modifier: Modifier = Modifier) {
    val licensePlate = when (entry) {
        is DayEntry.Active    -> entry.vehicle.licensePlate
        is DayEntry.Completed -> entry.operation.licensePlate
    }
    val vehicleType = when (entry) {
        is DayEntry.Active    -> entry.vehicle.vehicleType
        is DayEntry.Completed -> entry.operation.vehicleType
    }

    Card(
        modifier  = modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text  = licensePlate,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace, letterSpacing = 2.sp),
                )
                EntryStatusIcon(entry)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(vehicleType.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (entry is DayEntry.Active && entry.vehicle.spots > 1) {
                    Text("· ${entry.vehicle.spots} puestos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (entry is DayEntry.Completed) {
                    Text("· ${entry.operation.paymentMethod.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                when (entry) {
                    is DayEntry.Active    -> ActiveDetails(entry)
                    is DayEntry.Completed -> CompletedDetails(entry)
                }
            }
        }
    }
}

@Composable
private fun EntryStatusIcon(entry: DayEntry) {
    val (icon, tint) = when (entry) {
        is DayEntry.Active    -> Icons.Outlined.Schedule to Color(0xFFFF9800)
        is DayEntry.Completed -> when (entry.operation.status) {
            OperationStatus.COMPLETED -> Icons.Outlined.CheckCircle to Color(0xFF4CAF50)
            OperationStatus.CANCELLED -> Icons.Outlined.Cancel to MaterialTheme.colorScheme.error
        }
    }
    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = tint)
}

@Composable
private fun HistoryLabelValue(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface, align: Alignment.Horizontal = Alignment.Start) {
    Column(horizontalAlignment = align) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
    }
}

@Composable
private fun ActiveDetails(entry: DayEntry.Active) {
    val elapsed = Pricing.calculateMinutes(entry.vehicle.entryTime, System.currentTimeMillis())
    HistoryLabelValue(label = "Entrada", value = entry.vehicle.entryTime.toTimeFormat())
    HistoryLabelValue(label = "Tiempo", value = elapsed.toDurationFormat(), align = Alignment.CenterHorizontally)
    HistoryLabelValue(label = "Acumulado", value = entry.accruedAmount.toPesoFormat(), valueColor = MaterialTheme.colorScheme.secondary, align = Alignment.End)
}

@Composable
private fun CompletedDetails(entry: DayEntry.Completed) {
    val op = entry.operation
    HistoryLabelValue(label = "Entrada", value = op.entryTime.toTimeFormat())
    HistoryLabelValue(label = "Duración", value = op.durationMinutes.toDurationFormat(), align = Alignment.CenterHorizontally)
    HistoryLabelValue(label = "Cobrado", value = op.totalAmount.toPesoFormat(), valueColor = MaterialTheme.colorScheme.secondary, align = Alignment.End)
}

// ── Preview data ──────────────────────────────────────────────────────────────

private val sampleEntries = listOf(
    DayEntry.Active(
        vehicle       = Vehicle(id = 1L, licensePlate = "ABCD12", vehicleType = VehicleType.CAR, entryTime = System.currentTimeMillis() - 70 * 60_000L, status = VehicleStatus.INSIDE, spots = 1),
        accruedAmount = 2_000L,
    ),
    DayEntry.Active(
        vehicle       = Vehicle(id = 2L, licensePlate = "BGXX34", vehicleType = VehicleType.PICKUP, entryTime = System.currentTimeMillis() - 25 * 60_000L, status = VehicleStatus.INSIDE, spots = 2),
        accruedAmount = 1_000L,
    ),
    DayEntry.Completed(
        operation = Operation(
            transactionId   = "TXN-001",
            licensePlate    = "MOTO45",
            vehicleType     = VehicleType.MOTORCYCLE,
            entryTime       = System.currentTimeMillis() - 120 * 60_000L,
            exitTime        = System.currentTimeMillis() - 30 * 60_000L,
            durationMinutes = 90,
            totalAmount     = 3_000L,
            paymentMethod   = PaymentMethod.CARD,
            status          = OperationStatus.COMPLETED,
            synced          = true,
        ),
    ),
    DayEntry.Completed(
        operation = Operation(
            transactionId   = "TXN-002",
            licensePlate    = "BUS001",
            vehicleType     = VehicleType.BUS,
            entryTime       = System.currentTimeMillis() - 200 * 60_000L,
            exitTime        = System.currentTimeMillis() - 100 * 60_000L,
            durationMinutes = 100,
            totalAmount     = 4_000L,
            paymentMethod   = PaymentMethod.CASH,
            status          = OperationStatus.COMPLETED,
            synced          = false,
        ),
    ),
)

@Preview(showBackground = true, showSystemUi = true, name = "History — con datos")
@Composable
fun PreviewHistoryRedesigned() {
    AndroidAppTheme {
        HistoryContent(
            state = HistoryUiState(
                entries         = sampleEntries,
                collectedAmount = 7_000L,
                pendingAmount   = 3_000L,
                loading         = false,
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "History — vacío")
@Composable
fun PreviewHistoryEmpty() {
    AndroidAppTheme {
        HistoryContent(state = HistoryUiState(loading = false))
    }
}
