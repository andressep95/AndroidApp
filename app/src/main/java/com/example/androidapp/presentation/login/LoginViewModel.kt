package com.example.androidapp.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.androidapp.domain.repository.AuthRepository
import com.example.androidapp.domain.usecase.LoginUseCase
import com.example.androidapp.domain.usecase.LogoutUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val passwordVisible: Boolean = false,
)

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    val logoutUseCase: LogoutUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _loginSuccess = Channel<Unit>()
    val loginSuccess = _loginSuccess.receiveAsFlow()

    val hasActiveSession: Boolean
        get() = authRepository.getCurrentSession() != null

    fun onUsernameChange(value: String) =
        _state.update { it.copy(username = value, error = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, error = null) }

    fun onTogglePasswordVisibility() =
        _state.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun onLogin() {
        val s = _state.value
        if (s.loading || s.username.isBlank() || s.password.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            loginUseCase(s.username, s.password)
                .onSuccess {
                    _state.update { it.copy(loading = false) }
                    _loginSuccess.send(Unit)
                }
                .onFailure {
                    _state.update { it.copy(loading = false, error = "Usuario o contraseña incorrectos") }
                }
        }
    }

    fun resetState() = _state.update { LoginUiState() }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    LoginViewModel(
                        LoginUseCase(authRepository),
                        LogoutUseCase(authRepository),
                        authRepository,
                    ) as T
            }
    }
}
