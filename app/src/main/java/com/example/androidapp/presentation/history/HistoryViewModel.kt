package com.example.androidapp.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.androidapp.domain.model.Operation
import com.example.androidapp.domain.model.Pricing
import com.example.androidapp.domain.model.Vehicle
import com.example.androidapp.domain.repository.ParkingRepository
import com.example.androidapp.domain.usecase.GetActiveVehiclesUseCase
import com.example.androidapp.domain.usecase.GetDailyHistoryUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

sealed class DayEntry {
    data class Active(val vehicle: Vehicle, val accruedAmount: Long) : DayEntry()
    data class Completed(val operation: Operation) : DayEntry()

    val entryTime: Long
        get() = when (this) {
            is Active    -> vehicle.entryTime
            is Completed -> operation.entryTime
        }
}

data class HistoryUiState(
    val entries: List<DayEntry> = emptyList(),
    val collectedAmount: Long = 0L,
    val pendingAmount: Long = 0L,
    val loading: Boolean = true,
)

class HistoryViewModel(
    private val getDailyHistory: GetDailyHistoryUseCase,
    private val getActiveVehicles: GetActiveVehiclesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    private val ticker: Flow<Unit> = flow {
        while (true) { emit(Unit); delay(30_000) }
    }

    init {
        viewModelScope.launch {
            combine(getActiveVehicles(), getDailyHistory(), ticker) { vehicles, ops, _ ->
                val now = System.currentTimeMillis()
                val activeEntries = vehicles.map { v ->
                    DayEntry.Active(v, Pricing.calculateAmount(v.entryTime, now))
                }
                val completedEntries = ops.map { DayEntry.Completed(it) }
                HistoryUiState(
                    entries         = (activeEntries + completedEntries).sortedByDescending { it.entryTime },
                    collectedAmount = ops.sumOf { it.totalAmount },
                    pendingAmount   = activeEntries.sumOf { it.accruedAmount },
                    loading         = false,
                )
            }.collect { _state.value = it }
        }
    }

    companion object {
        fun provideFactory(repository: ParkingRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    HistoryViewModel(
                        getDailyHistory   = GetDailyHistoryUseCase(repository),
                        getActiveVehicles = GetActiveVehiclesUseCase(repository),
                    ) as T
            }
    }
}
