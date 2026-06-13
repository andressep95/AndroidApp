package com.example.androidapp.presentation.operation

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.androidapp.ui.theme.AndroidAppTheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidapp.BuildConfig
import com.example.androidapp.data.tuu.TuuConfig
import com.example.androidapp.data.tuu.TuuPaymentRequest
import com.example.androidapp.data.tuu.TuuPaymentResponse
import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.model.VehicleStatus
import com.example.androidapp.domain.model.VehicleType
import com.example.androidapp.presentation.components.LicensePlateTextField
import com.example.androidapp.presentation.components.StatCard
import com.example.androidapp.presentation.components.VehicleTypeSelector
import com.example.androidapp.presentation.util.toDurationFormat
import com.example.androidapp.presentation.util.toPesoFormat
import com.example.androidapp.presentation.util.toTimeFormat
import com.google.gson.Gson

@Composable
fun OperationScreen(viewModel: OperationViewModel) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val gson = remember { Gson() }
    var showCashDialog by remember { mutableStateOf(false) }

    val tuuLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val json = result.data?.getStringExtra("transactionResult")
        if (result.resultCode == Activity.RESULT_OK && json != null) {
            runCatching {
                val r = gson.fromJson(json, TuuPaymentResponse::class.java)
                viewModel.onCardPaymentResult(r.transactionStatus, r.sequenceNumber.ifBlank { null })
            }.onFailure { viewModel.onCardPaymentResult(false, null) }
        } else {
            viewModel.onCardPaymentResult(false, null)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.launchTuuEvent.collect { request -> launchTuu(context, request, gson, tuuLauncher) }
    }

    val displayMessage = state.snackbarMessage ?: state.error
    LaunchedEffect(displayMessage) {
        displayMessage?.let { snackbarHostState.showSnackbar(it); viewModel.onSnackbarShown() }
    }

    OperationContent(
        state               = state,
        snackbarHostState   = snackbarHostState,
        showCashDialog      = showCashDialog,
        onShowCashDialog    = { showCashDialog = it },
        onModeChange        = viewModel::onModeChange,
        onEntryLicensePlate = viewModel::onEntryLicensePlateChange,
        onVehicleType       = viewModel::onVehicleTypeChange,
        onSpotsChange       = viewModel::onSpotsChange,
        onRegister          = viewModel::onRegisterEntry,
        onExitLicensePlate  = viewModel::onExitLicensePlateChange,
        onSearch            = viewModel::onSearch,
        onSelectVehicle     = viewModel::onSelectVehicle,
        onCard              = viewModel::onPayWithCard,
        onCashConfirm       = viewModel::onPayWithCash,
        onNew               = viewModel::onNewOperation,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OperationContent(
    state: OperationUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    showCashDialog: Boolean = false,
    onShowCashDialog: (Boolean) -> Unit = {},
    onModeChange: (OperationMode) -> Unit = {},
    onEntryLicensePlate: (String) -> Unit = {},
    onVehicleType: (VehicleType) -> Unit = {},
    onSpotsChange: (Int) -> Unit = {},
    onRegister: () -> Unit = {},
    onExitLicensePlate: (String) -> Unit = {},
    onSearch: () -> Unit = {},
    onSelectVehicle: (Vehicle) -> Unit = {},
    onCard: () -> Unit = {},
    onCashConfirm: () -> Unit = {},
    onNew: () -> Unit = {},
) {
    if (showCashDialog) {
        AlertDialog(
            onDismissRequest = { onShowCashDialog(false) },
            containerColor   = MaterialTheme.colorScheme.surface,
            title = { Text("Confirma pago en efectivo") },
            text  = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Vehículo: ${state.foundVehicle?.licensePlate ?: ""}")
                    Text("Amount:")
                    Text(state.calculatedAmount.toPesoFormat(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = { onShowCashDialog(false); onCashConfirm() },
                    shape = RoundedCornerShape(12.dp)) { Text("Confirmar")}
            },
            dismissButton = {
                OutlinedButton(
                    onClick  = { onShowCashDialog(false) },
                    shape    = RoundedCornerShape(12.dp),
                    border   = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary, containerColor = MaterialTheme.colorScheme.surface),
                ) { Text("Cancelar") }
            },
        )
    }

    Scaffold(
        snackbarHost        = { SnackbarHost(snackbarHostState) },
        containerColor      = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            ModeSelector(selectedMode = state.mode, onModeChange = onModeChange)

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState    = state.mode,
                modifier       = Modifier.weight(1f),
                transitionSpec = {
                    val forward = targetState == OperationMode.EXIT
                    (slideInHorizontally { if (forward) it else -it } + fadeIn()) togetherWith
                    (slideOutHorizontally { if (forward) -it else it } + fadeOut())
                },
                label = "mode_transition",
            ) { mode ->
                when (mode) {
                    OperationMode.ENTRY -> EntryContent(state = state, onLicensePlate = onEntryLicensePlate, onVehicleType = onVehicleType, onSpotsChange = onSpotsChange, onRegister = onRegister)
                    OperationMode.EXIT  -> ExitContent(state = state, onLicensePlate = onExitLicensePlate, onSearch = onSearch, onSelectVehicle = onSelectVehicle, onCard = onCard, onCash = { onShowCashDialog(true) }, onNew = onNew)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeSelector(
    selectedMode: OperationMode,
    onModeChange: (OperationMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        OperationMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selectedMode == mode,
                onClick  = { onModeChange(mode) },
                shape    = SegmentedButtonDefaults.itemShape(index = index, count = 2, baseShape = RoundedCornerShape(8.dp)),
                colors   = SegmentedButtonDefaults.colors(
                    activeContainerColor    = MaterialTheme.colorScheme.primary,
                    activeContentColor      = MaterialTheme.colorScheme.onPrimary,
                    activeBorderColor       = MaterialTheme.colorScheme.primary,
                    inactiveContainerColor  = MaterialTheme.colorScheme.surface,
                    inactiveContentColor    = MaterialTheme.colorScheme.primary,
                    inactiveBorderColor     = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text(
                    if (mode == OperationMode.ENTRY) "ENTRADA" else "SALIDA",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }
        }
    }
}
@Composable
private fun EntryContent(
    state: OperationUiState,
    onLicensePlate: (String) -> Unit,
    onVehicleType: (VehicleType) -> Unit,
    onSpotsChange: (Int) -> Unit,
    onRegister: () -> Unit,
) {
    val freeSpots = state.totalSpots - state.occupiedSpots

    Column(
        modifier            = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Form card
        Card(
            modifier  = Modifier.fillMaxWidth(),
            colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier            = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LicensePlateTextField(value = state.entryLicensePlate, onValueChange = onLicensePlate, onDone = onRegister)
                VehicleTypeSelector(selected = state.vehicleType, onSelect = onVehicleType, modifier = Modifier.fillMaxWidth())

                val isMoto = state.vehicleType == VehicleType.MOTORCYCLE
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Text("Puestos a ocupar", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        FilledTonalIconButton(
                            onClick  = { onSpotsChange(-1) },
                            enabled  = !isMoto && state.spotsToOccupy > 1,
                            shape    = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(36.dp),
                        ) { Icon(Icons.Filled.Remove, contentDescription = "Reducir puestos", modifier = Modifier.size(16.dp)) }

                        Text(
                            text      = state.spotsToOccupy.toString(),
                            style     = MaterialTheme.typography.titleLarge,
                            modifier  = Modifier.width(32.dp),
                            textAlign = TextAlign.Center,
                        )

                        FilledTonalIconButton(
                            onClick  = { onSpotsChange(1) },
                            enabled  = !isMoto && state.spotsToOccupy < 10,
                            shape    = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(36.dp),
                        ) { Icon(Icons.Filled.Add, contentDescription = "Agregar puestos", modifier = Modifier.size(16.dp)) }
                    }
                }
            }
        }

        // Puestos stats — inline row with label
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            StatCard(
                title          = "Ocupados",
                content        = state.occupiedSpots.toString(),
                modifier       = Modifier.weight(1f),
                icon           = Icons.Outlined.DirectionsCar,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor   = MaterialTheme.colorScheme.onPrimaryContainer,
                labelColor     = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            )
            StatCard(
                title          = "Libres",
                content        = freeSpots.toString(),
                modifier       = Modifier.weight(1f),
                icon           = Icons.Outlined.CheckCircle,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor   = MaterialTheme.colorScheme.onSecondaryContainer,
                labelColor     = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
            )
        }

        Spacer(modifier = Modifier.defaultMinSize(minHeight = 16.dp).weight(1f))

        Button(
            onClick  = onRegister,
            enabled  = state.entryLicensePlate.isNotBlank() && !state.loading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(12.dp),
        ) {
            if (state.loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("REGISTRAR ENTRADA", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ExitContent(
    state: OperationUiState,
    onLicensePlate: (String) -> Unit,
    onSearch: () -> Unit,
    onSelectVehicle: (Vehicle) -> Unit,
    onCard: () -> Unit,
    onCash: () -> Unit,
    onNew: () -> Unit,
) {
    if (state.operationCompleted) {
        OperationCompleted(message = state.successMessage ?: "Operación completada", onNew = onNew)
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier              = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment     = Alignment.Bottom,
        ) {
            LicensePlateTextField(value = state.exitLicensePlate, onValueChange = onLicensePlate, onDone = onSearch, label = "Buscar Patente", modifier = Modifier.weight(1f))
            Button(
                onClick  = onSearch,
                enabled  = state.exitLicensePlate.isNotBlank() && !state.loading,
                modifier = Modifier.height(56.dp),
                shape    = RoundedCornerShape(12.dp),
            ) {
                if (state.loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Icon(Icons.Filled.Search, contentDescription = "Buscar")
            }
        }

        AnimatedVisibility(visible = state.foundVehicle != null, enter = fadeIn() + slideInHorizontally { it / 2 }) {
            state.foundVehicle?.let { vehicle ->
                VehicleCard(vehicle = vehicle, amount = state.calculatedAmount, duration = state.parkedMinutes.toDurationFormat(), processing = state.processingPayment, onCard = onCard, onCash = onCash)
            }
        }

        if (state.foundVehicle == null) {
            if (state.activeVehicleList.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.DirectionsCar, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        Text("Sin vehículos en el estacionamiento", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier            = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.activeVehicleList, key = { it.vehicle.id }) { entry ->
                        ActiveVehicleCompactCard(entry = entry, onClick = { onSelectVehicle(entry.vehicle) })
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ActiveVehicleCompactCard(
    entry: ActiveVehicleEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier  = modifier.fillMaxWidth().clickable { onClick() },
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier            = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text  = entry.vehicle.licensePlate,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace, letterSpacing = 2.sp),
                )
                Text(entry.vehicle.vehicleType.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CompactLabelValue(label = "Entrada", value = entry.vehicle.entryTime.toTimeFormat())
                CompactLabelValue(label = "Tiempo", value = entry.elapsedMinutes.toDurationFormat(), align = Alignment.CenterHorizontally)
                CompactLabelValue(label = "Acumulado", value = entry.accruedAmount.toPesoFormat(), valueColor = MaterialTheme.colorScheme.secondary, align = Alignment.End)
            }
        }
    }
}

@Composable
private fun CompactLabelValue(
    label: String,
    value: String,
    align: Alignment.Horizontal = Alignment.Start,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(horizontalAlignment = align) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
    }
}

@Composable
private fun VehicleCard(
    vehicle: Vehicle,
    amount: Long,
    duration: String,
    processing: Boolean,
    onCard: () -> Unit,
    onCash: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(vehicle.licensePlate, style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.sp))
                Text(vehicle.vehicleType.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Entrada", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(vehicle.entryTime.toTimeFormat(), style = MaterialTheme.typography.titleMedium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Duración", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(duration, style = MaterialTheme.typography.titleMedium)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("TOTAL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount.toPesoFormat(), style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (processing) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = onCard,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("PAGO CON TARJETA", style = MaterialTheme.typography.labelLarge)
                    }
                }
                OutlinedButton(
                    onClick  = onCash,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape    = RoundedCornerShape(12.dp),
                    border   = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary, containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AttachMoney, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("PAGO CON EFECTIVO", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun OperationCompleted(message: String, onNew: () -> Unit) {
    Column(
        modifier            = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Column(
                modifier            = Modifier.fillMaxWidth().padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(message, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick  = onNew,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(12.dp),
        ) { Text("NUEVA OPERACIÓN", style = MaterialTheme.typography.labelLarge) }
    }
}

// ── Previews ─────────────────────────────────────────────────────────────────

private val previewVehicle = Vehicle(
    id           = 1L,
    licensePlate = "ABCD12",
    vehicleType  = VehicleType.CAR,
    entryTime    = System.currentTimeMillis() - 90 * 60_000L,
    status       = VehicleStatus.INSIDE,
)

@Preview(showBackground = true, name = "Entry screen")
@Composable
fun PreviewEntryScreen() {
    AndroidAppTheme {
        EntryContent(
            state          = OperationUiState(activeVehicles = 3, occupiedSpots = 12, totalSpots = 50),
            onLicensePlate = {},
            onVehicleType  = {},
            onSpotsChange  = {},
            onRegister     = {},
        )
    }
}

@Preview(showBackground = true, name = "Exit — vehicle found")
@Composable
fun PreviewExitWithVehicle() {
    AndroidAppTheme {
        ExitContent(
            state          = OperationUiState(
                mode             = OperationMode.EXIT,
                exitLicensePlate = "ABCD12",
                foundVehicle     = previewVehicle,
                calculatedAmount = 2500L,
                parkedMinutes    = 90,
            ),
            onLicensePlate  = {},
            onSearch        = {},
            onSelectVehicle = {},
            onCard          = {},
            onCash          = {},
            onNew           = {},
        )
    }
}

@Preview(showBackground = true, name = "Exit — operation completed")
@Composable
fun PreviewOperationCompleted() {
    AndroidAppTheme {
        OperationCompleted(
            message = "Pago con Tarjeta — ABCD12",
            onNew   = {},
        )
    }
}

@Preview(showBackground = true, name = "Vehicle card — processing")
@Composable
fun PreviewVehicleCardProcessing() {
    AndroidAppTheme {
        VehicleCard(
            vehicle    = previewVehicle,
            amount     = 2500L,
            duration   = "1h 30min",
            processing = true,
            onCard     = {},
            onCash     = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Operation — entry mode")
@Composable
fun PreviewOperationEntry() {
    AndroidAppTheme {
        OperationContent(state = OperationUiState(mode = OperationMode.ENTRY, activeVehicles = 3))
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Operation — exit mode")
@Composable
fun PreviewOperationExit() {
    AndroidAppTheme {
        OperationContent(
            state = OperationUiState(
                mode             = OperationMode.EXIT,
                exitLicensePlate = "ABCD12",
                foundVehicle     = previewVehicle,
                calculatedAmount = 2500L,
                parkedMinutes    = 90,
            )
        )
    }
}

private fun launchTuu(context: android.content.Context, request: TuuPaymentRequest, gson: Gson, launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
    val pkg = if (BuildConfig.DEBUG) TuuConfig.PACKAGE_DEV else TuuConfig.PACKAGE_PROD
    val intent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return
    intent.action = Intent.ACTION_SEND
    intent.flags  = 0
    intent.putExtra(Intent.EXTRA_TEXT, gson.toJson(request))
    intent.type   = "text/json"
    launcher.launch(intent)
}
