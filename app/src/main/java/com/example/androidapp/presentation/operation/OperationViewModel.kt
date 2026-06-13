package com.example.androidapp.presentation.operation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.androidapp.data.printer.EntryReceiptBuilder
import com.example.androidapp.data.printer.PrinterService
import com.example.androidapp.data.tuu.TuuCustomField
import com.example.androidapp.data.tuu.TuuExtraData
import com.example.androidapp.data.tuu.TuuPaymentRequest
import com.example.androidapp.domain.model.PaymentMethod
import com.example.androidapp.domain.model.Pricing
import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.model.VehicleType
import com.example.androidapp.domain.repository.AuthRepository
import com.example.androidapp.domain.repository.OrganizationRepository
import com.example.androidapp.domain.repository.ParkingRepository
import com.example.androidapp.domain.usecase.FindActiveVehicleUseCase
import com.example.androidapp.domain.usecase.RegisterEntryUseCase
import com.example.androidapp.domain.usecase.RegisterExitUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OperationMode { ENTRY, EXIT }

data class ActiveVehicleEntry(
    val vehicle: Vehicle,
    val accruedAmount: Long,
    val elapsedMinutes: Int,
)

data class OperationUiState(
    val mode: OperationMode = OperationMode.ENTRY,
    // Entry
    val entryLicensePlate: String = "",
    val vehicleType: VehicleType = VehicleType.CAR,
    val spotsToOccupy: Int = 1,
    val activeVehicles: Int = 0,
    val occupiedSpots: Int = 0,
    val totalSpots: Int = 50,
    // Exit
    val exitLicensePlate: String = "",
    val foundVehicle: Vehicle? = null,
    val calculatedAmount: Long = 0L,
    val parkedMinutes: Int = 0,
    val processingPayment: Boolean = false,
    val operationCompleted: Boolean = false,
    val successMessage: String? = null,
    val activeVehicleList: List<ActiveVehicleEntry> = emptyList(),
    // Common
    val loading: Boolean = false,
    val error: String? = null,
    val snackbarMessage: String? = null,
)

class OperationViewModel(
    private val registerEntry: RegisterEntryUseCase,
    private val findActiveVehicle: FindActiveVehicleUseCase,
    private val registerExit: RegisterExitUseCase,
    private val repository: ParkingRepository,
    private val printer: PrinterService,
    private val orgRepository: OrganizationRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OperationUiState())
    val state: StateFlow<OperationUiState> = _state.asStateFlow()

    private val _launchTuuEvent = Channel<TuuPaymentRequest>()
    val launchTuuEvent = _launchTuuEvent.receiveAsFlow()

    private val ticker: Flow<Unit> = flow {
        while (true) { emit(Unit); delay(30_000) }
    }

    init {
        viewModelScope.launch {
            combine(repository.getActiveVehicles(), ticker) { list, _ ->
                val now = System.currentTimeMillis()
                list.map { v ->
                    ActiveVehicleEntry(
                        vehicle        = v,
                        accruedAmount  = Pricing.calculateAmount(v.entryTime, now),
                        elapsedMinutes = Pricing.calculateMinutes(v.entryTime, now),
                    )
                }
            }.collect { entries ->
                _state.update {
                    it.copy(
                        activeVehicles    = entries.size,
                        occupiedSpots     = entries.sumOf { e -> e.vehicle.spots },
                        activeVehicleList = entries,
                    )
                }
            }
        }
    }

    fun onModeChange(mode: OperationMode) = _state.update {
        it.copy(
            mode               = mode,
            error              = null,
            snackbarMessage    = null,
            foundVehicle       = null,
            operationCompleted = false,
            successMessage     = null,
        )
    }

    // ── ENTRY ────────────────────────────────────────────────
    fun onEntryLicensePlateChange(value: String) =
        _state.update { it.copy(entryLicensePlate = value.uppercase().take(8), error = null) }

    fun onVehicleTypeChange(type: VehicleType) =
        _state.update { it.copy(vehicleType = type, spotsToOccupy = if (type == VehicleType.MOTORCYCLE) 1 else it.spotsToOccupy) }

    fun onSpotsChange(delta: Int) =
        _state.update { it.copy(spotsToOccupy = (it.spotsToOccupy + delta).coerceIn(1, 10)) }

    fun onRegisterEntry() {
        val s = _state.value
        if (s.loading || s.entryLicensePlate.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            registerEntry(s.entryLicensePlate, s.vehicleType, s.spotsToOccupy)
                .onSuccess { v ->
                    _state.update {
                        it.copy(loading = false, entryLicensePlate = "", spotsToOccupy = 1, snackbarMessage = "✓ ${v.licensePlate} registrado")
                    }
                    printEntryTicket(v.licensePlate, v.vehicleType, v.entryTime)
                }
                .onFailure { e ->
                    _state.update { it.copy(loading = false, error = e.message) }
                }
        }
    }

    private fun printEntryTicket(licensePlate: String, vehicleType: VehicleType, entryTime: Long) {
        val session = authRepository.getCurrentSession() ?: return
        viewModelScope.launch {
            val (org, branch) = orgRepository.getOrganizationForBranch(session.branchId) ?: return@launch
            printer.print(
                EntryReceiptBuilder.build(
                    organization = org,
                    branch       = branch,
                    operatorName = session.username,
                    licensePlate = licensePlate,
                    vehicleType  = vehicleType,
                    entryTime    = entryTime,
                )
            )
        }
    }

    // ── EXIT ─────────────────────────────────────────────────
    fun onExitLicensePlateChange(value: String) =
        _state.update { it.copy(exitLicensePlate = value.uppercase().take(8), error = null, foundVehicle = null) }

    fun onSearch() {
        val plate = _state.value.exitLicensePlate.trim()
        if (plate.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, foundVehicle = null, error = null) }
            val vehicle = findActiveVehicle(plate)
            if (vehicle == null) {
                _state.update { it.copy(loading = false, error = "Vehículo $plate no encontrado") }
            } else {
                val now = System.currentTimeMillis()
                _state.update {
                    it.copy(
                        loading          = false,
                        foundVehicle     = vehicle,
                        calculatedAmount = Pricing.calculateAmount(vehicle.entryTime, now),
                        parkedMinutes    = Pricing.calculateMinutes(vehicle.entryTime, now),
                    )
                }
            }
        }
    }

    fun onSelectVehicle(vehicle: Vehicle) {
        val now = System.currentTimeMillis()
        _state.update {
            it.copy(
                exitLicensePlate = vehicle.licensePlate,
                foundVehicle     = vehicle,
                calculatedAmount = Pricing.calculateAmount(vehicle.entryTime, now),
                parkedMinutes    = Pricing.calculateMinutes(vehicle.entryTime, now),
                error            = null,
            )
        }
    }

    fun onPayWithCard() {
        val v = _state.value.foundVehicle ?: return
        val amount = _state.value.calculatedAmount
        viewModelScope.launch {
            _state.update { it.copy(processingPayment = true) }
            _launchTuuEvent.send(
                TuuPaymentRequest(
                    amount    = amount.toInt(),
                    method    = 0,
                    dteType   = 48,
                    extraData = TuuExtraData(
                        netAmount     = amount.toInt(),
                        sourceName    = "ParkingApp",
                        sourceVersion = "1.0.0",
                        customFields  = listOf(
                            TuuCustomField("plate", v.licensePlate, print = true),
                            TuuCustomField("type", v.vehicleType.label, print = true),
                        )
                    )
                )
            )
        }
    }

    fun onCardPaymentResult(success: Boolean, sequenceNumber: String?) {
        val v = _state.value.foundVehicle ?: return
        if (!success) {
            _state.update { it.copy(processingPayment = false, error = "Payment rejected or cancelled") }
            return
        }
        viewModelScope.launch {
            registerExit(v, PaymentMethod.CARD, sequenceNumber)
                .onSuccess { _state.update { it.copy(processingPayment = false, operationCompleted = true, successMessage = "✓ Card payment — ${v.licensePlate}") } }
                .onFailure { e -> _state.update { it.copy(processingPayment = false, error = e.message) } }
        }
    }

    fun onPayWithCash() {
        val v = _state.value.foundVehicle ?: return
        viewModelScope.launch {
            _state.update { it.copy(processingPayment = true) }
            registerExit(v, PaymentMethod.CASH, null)
                .onSuccess { _state.update { it.copy(processingPayment = false, operationCompleted = true, successMessage = "✓ Cash payment — ${v.licensePlate}") } }
                .onFailure { e -> _state.update { it.copy(processingPayment = false, error = e.message) } }
        }
    }

    fun onNewOperation() = _state.update {
        it.copy(exitLicensePlate = "", foundVehicle = null, operationCompleted = false, successMessage = null)
    }

    fun onSnackbarShown() = _state.update { it.copy(snackbarMessage = null, error = null) }

    companion object {
        fun provideFactory(
            repository: ParkingRepository,
            printer: PrinterService,
            orgRepository: OrganizationRepository,
            authRepository: AuthRepository,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    OperationViewModel(
                        RegisterEntryUseCase(repository),
                        FindActiveVehicleUseCase(repository),
                        RegisterExitUseCase(repository),
                        repository,
                        printer,
                        orgRepository,
                        authRepository,
                    ) as T
            }
    }
}
