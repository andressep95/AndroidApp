package com.example.androidapp.presentation.shift

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.androidapp.data.printer.PrinterService
import com.example.androidapp.data.printer.PrintResult
import com.example.androidapp.data.printer.ShiftReceiptBuilder
import com.example.androidapp.domain.model.Shift
import com.example.androidapp.domain.repository.ShiftRepository
import com.example.androidapp.domain.usecase.CloseShiftUseCase
import com.example.androidapp.domain.usecase.GetActiveShiftUseCase
import com.example.androidapp.domain.usecase.GetCashOpsTotalUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CloseShiftUiState(
    val shift: Shift? = null,
    val cashOpsTotal: Long = 0L,
    val countedCashInput: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val printWarning: String? = null,
    val success: Boolean = false,
)

class CloseShiftViewModel(
    private val closeShiftUseCase: CloseShiftUseCase,
    private val getActiveShiftUseCase: GetActiveShiftUseCase,
    private val getCashOpsTotalUseCase: GetCashOpsTotalUseCase,
    private val printerService: PrinterService,
) : ViewModel() {

    private val _state = MutableStateFlow(CloseShiftUiState())
    val state: StateFlow<CloseShiftUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val shift = getActiveShiftUseCase.once()
            val cashOpsTotal = if (shift != null) getCashOpsTotalUseCase(shift.openedAt) else 0L
            _state.update { it.copy(shift = shift, cashOpsTotal = cashOpsTotal) }
        }
    }

    fun onCountedCashChange(value: String) {
        if (value.all { it.isDigit() }) {
            _state.update { it.copy(countedCashInput = value, error = null) }
        }
    }

    fun onConfirm() {
        val s = _state.value
        val shiftId = s.shift?.id ?: return
        val counted = s.countedCashInput.toLongOrNull() ?: 0L
        if (s.loading) return

        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, printWarning = null) }
            closeShiftUseCase(shiftId, counted)
                .onSuccess { closedShift ->
                    val receipt = ShiftReceiptBuilder.build(closedShift)
                    val printResult = printerService.print(receipt)
                    val warning = if (printResult is PrintResult.Error) printResult.message else null
                    _state.update { it.copy(loading = false, success = true, printWarning = warning) }
                }
                .onFailure { e ->
                    _state.update { it.copy(loading = false, error = e.message) }
                }
        }
    }

    companion object {
        fun provideFactory(
            shiftRepository: ShiftRepository,
            printerService: PrinterService,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CloseShiftViewModel(
                    CloseShiftUseCase(shiftRepository),
                    GetActiveShiftUseCase(shiftRepository),
                    GetCashOpsTotalUseCase(shiftRepository),
                    printerService,
                ) as T
        }
    }
}
