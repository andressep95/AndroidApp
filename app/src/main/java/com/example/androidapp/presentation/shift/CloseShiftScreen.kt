package com.example.androidapp.presentation.shift

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.androidapp.presentation.util.toPesoFormat
import com.example.androidapp.presentation.util.toTimeFormat

@Composable
fun CloseShiftScreen(
    viewModel: CloseShiftViewModel,
    onShiftClosed: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.success) {
        if (state.success) onShiftClosed()
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector        = Icons.Outlined.Lock,
                contentDescription = null,
                modifier           = Modifier.size(56.dp),
                tint               = MaterialTheme.colorScheme.primary,
            )

            Text(
                text  = "Cierre de Turno",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )

            state.shift?.let { shift ->
                Text(
                    text  = "Apertura: ${shift.openedAt.toTimeFormat()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Cash summary card
            Card(
                modifier  = Modifier.fillMaxWidth(),
                colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier            = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text  = "Resumen de Caja",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    val initialCash  = state.shift?.initialCash ?: 0L
                    val cashOpsTotal = state.shift?.cashOpsTotal ?: state.cashOpsTotal
                    val expected     = initialCash + cashOpsTotal

                    SummaryRow("Fondo Inicial",    initialCash.toPesoFormat())
                    SummaryRow("Cobros Efectivo",  cashOpsTotal.toPesoFormat())
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryRow("Total Esperado",   expected.toPesoFormat(), bold = true)
                }
            }

            // Counted cash input
            Card(
                modifier  = Modifier.fillMaxWidth(),
                colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier            = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text  = "Cuenta el efectivo en caja",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    OutlinedTextField(
                        value         = state.countedCashInput,
                        onValueChange = viewModel::onCountedCashChange,
                        label         = { Text("Efectivo Contado") },
                        prefix        = { Text("$ ") },
                        singleLine    = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction    = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { viewModel.onConfirm() }),
                        isError         = state.error != null,
                        supportingText  = state.error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier        = Modifier.fillMaxWidth(),
                        shape           = RoundedCornerShape(12.dp),
                    )

                    // Live difference
                    val counted  = state.countedCashInput.toLongOrNull()
                    if (counted != null) {
                        val initialCash  = state.shift?.initialCash ?: 0L
                        val cashOpsTotal = state.shift?.cashOpsTotal ?: state.cashOpsTotal
                        val expected     = initialCash + cashOpsTotal
                        val diff         = counted - expected
                        val (label, color) = when {
                            diff > 0  -> "SOBRANTE ${diff.toPesoFormat()}"  to Color(0xFF2E7D32)
                            diff < 0  -> "FALTANTE ${(-diff).toPesoFormat()}" to MaterialTheme.colorScheme.error
                            else      -> "CUADRADO"                          to MaterialTheme.colorScheme.secondary
                        }
                        Text(
                            text      = label,
                            style     = MaterialTheme.typography.titleLarge,
                            color     = color,
                            modifier  = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            // Print warning (if printer unavailable but close succeeded)
            state.printWarning?.let { warning ->
                Text(
                    text  = "Aviso impresora: $warning",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick  = viewModel::onConfirm,
                enabled  = !state.loading && state.countedCashInput.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape    = RoundedCornerShape(12.dp),
            ) {
                if (state.loading) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color       = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text("CERRAR TURNO E IMPRIMIR", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        Text(
            text  = label,
            style = if (bold) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text  = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
