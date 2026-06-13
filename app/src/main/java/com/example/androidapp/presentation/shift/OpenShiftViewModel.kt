package com.example.androidapp.presentation.shift

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.androidapp.domain.repository.AuthRepository
import com.example.androidapp.domain.repository.ShiftRepository
import com.example.androidapp.domain.usecase.OpenShiftUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OpenShiftUiState(
    val amountInput: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class OpenShiftViewModel(
    private val openShiftUseCase: OpenShiftUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OpenShiftUiState())
    val state: StateFlow<OpenShiftUiState> = _state.asStateFlow()

    fun onAmountChange(value: String) {
        if (value.all { it.isDigit() }) {
            _state.update { it.copy(amountInput = value, error = null) }
        }
    }

    fun onConfirm() {
        val raw = _state.value.amountInput.toLongOrNull() ?: 0L
        if (_state.value.loading) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val session = authRepository.getCurrentSession()
            openShiftUseCase(
                userId      = session?.userId ?: 0L,
                username    = session?.username ?: "operator",
                initialCash = raw,
            ).onSuccess {
                _state.update { it.copy(loading = false, success = true) }
            }.onFailure { e ->
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    companion object {
        fun provideFactory(
            shiftRepository: ShiftRepository,
            authRepository: AuthRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OpenShiftViewModel(
                    OpenShiftUseCase(shiftRepository),
                    authRepository,
                ) as T
        }
    }
}
