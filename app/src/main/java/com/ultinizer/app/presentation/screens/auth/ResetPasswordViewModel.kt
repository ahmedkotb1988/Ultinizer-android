package com.ultinizer.app.presentation.screens.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResetPasswordUiState(
    val password: String = "",
    val confirmPassword: String = "",
    val error: String? = null,
    val isLoading: Boolean = false,
    val success: Boolean = false,
)

sealed interface ResetPasswordEvent {
    data object NavigateToLogin : ResetPasswordEvent
}

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val token: String = savedStateHandle["token"] ?: ""

    private val _state = MutableStateFlow(ResetPasswordUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<ResetPasswordEvent>()
    val events = _events.asSharedFlow()

    fun onPasswordChange(password: String) {
        _state.value = _state.value.copy(password = password, error = null)
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _state.value = _state.value.copy(confirmPassword = confirmPassword, error = null)
    }

    fun submit() {
        val password = _state.value.password
        val confirmPassword = _state.value.confirmPassword

        if (password.length < 8) {
            _state.value = _state.value.copy(error = "Password must be at least 8 characters")
            return
        }
        if (password != confirmPassword) {
            _state.value = _state.value.copy(error = "Passwords do not match")
            return
        }
        if (token.isBlank()) {
            _state.value = _state.value.copy(error = "Invalid reset token")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            authRepository.resetPassword(token, password)
                .onSuccess {
                    _state.value = _state.value.copy(isLoading = false, success = true)
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to reset password",
                    )
                }
        }
    }

    fun navigateToLogin() {
        viewModelScope.launch {
            _events.emit(ResetPasswordEvent.NavigateToLogin)
        }
    }
}
