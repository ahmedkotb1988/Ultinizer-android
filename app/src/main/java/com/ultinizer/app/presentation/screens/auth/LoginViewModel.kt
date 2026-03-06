package com.ultinizer.app.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.data.storage.BiometricHelper
import com.ultinizer.app.data.storage.PreferencesStorage
import com.ultinizer.app.domain.model.AuthResult
import com.ultinizer.app.domain.usecase.auth.LoginUseCase
import com.ultinizer.app.domain.usecase.auth.GetMeUseCase
import com.ultinizer.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val error: String? = null,
    val isLoading: Boolean = false,
    val showBiometricButton: Boolean = false,
    val awaitingBiometric: Boolean = false,
)

sealed interface LoginEvent {
    data object NavigateToDashboard : LoginEvent
    data object NavigateToHouseholdSetup : LoginEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val getMeUseCase: GetMeUseCase,
    private val authRepository: AuthRepository,
    private val preferencesStorage: PreferencesStorage,
    val biometricHelper: BiometricHelper,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>()
    val events = _events.asSharedFlow()

    val isLoggedIn: Boolean get() = authRepository.isLoggedIn()

    fun onEmailChange(email: String) {
        _state.value = _state.value.copy(email = email, emailError = null, error = null)
    }

    fun onPasswordChange(password: String) {
        _state.value = _state.value.copy(password = password, passwordError = null, error = null)
    }

    fun login() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            loginUseCase(
                email = _state.value.email,
                password = _state.value.password,
            ).onSuccess { result ->
                _state.value = _state.value.copy(isLoading = false)
                navigateAfterAuth(result)
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message ?: "Login failed",
                )
            }
        }
    }

    fun checkSession() {
        if (!authRepository.isLoggedIn()) return

        viewModelScope.launch {
            val biometricEnabled = preferencesStorage.getBiometricEnabled()
            val biometricAvailable = biometricHelper.isAvailable()

            if (biometricEnabled && biometricAvailable) {
                // Wait for biometric auth before proceeding
                _state.value = _state.value.copy(
                    awaitingBiometric = true,
                    showBiometricButton = true,
                )
            } else {
                // No biometric - auto-login with existing tokens
                proceedWithSession()
            }
        }
    }

    fun onBiometricSuccess() {
        viewModelScope.launch {
            _state.value = _state.value.copy(awaitingBiometric = false)
            proceedWithSession()
        }
    }

    fun onBiometricFailed() {
        _state.value = _state.value.copy(
            awaitingBiometric = false,
            showBiometricButton = true,
        )
    }

    private suspend fun proceedWithSession() {
        _state.value = _state.value.copy(isLoading = true)
        getMeUseCase().onSuccess { result ->
            _state.value = _state.value.copy(isLoading = false)
            navigateAfterAuth(result)
        }.onFailure {
            _state.value = _state.value.copy(isLoading = false)
            authRepository.clearSession()
        }
    }

    private suspend fun navigateAfterAuth(result: AuthResult) {
        if (result.household != null || result.user.householdId != null) {
            _events.emit(LoginEvent.NavigateToDashboard)
        } else {
            _events.emit(LoginEvent.NavigateToHouseholdSetup)
        }
    }
}
