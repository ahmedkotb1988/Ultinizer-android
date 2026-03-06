package com.ultinizer.app.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.usecase.auth.ChangePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val error: String? = null,
    val isLoading: Boolean = false,
    val success: Boolean = false,
)

sealed interface ChangePasswordEvent {
    data object NavigateBack : ChangePasswordEvent
}

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val changePasswordUseCase: ChangePasswordUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ChangePasswordUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<ChangePasswordEvent>()
    val events = _events.asSharedFlow()

    fun onCurrentPasswordChange(v: String) { _state.value = _state.value.copy(currentPassword = v, error = null, success = false) }
    fun onNewPasswordChange(v: String) { _state.value = _state.value.copy(newPassword = v, error = null, success = false) }
    fun onConfirmPasswordChange(v: String) { _state.value = _state.value.copy(confirmPassword = v, error = null, success = false) }

    fun submit() {
        val s = _state.value
        if (s.newPassword != s.confirmPassword) {
            _state.value = s.copy(error = "Passwords do not match")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            changePasswordUseCase(s.currentPassword, s.newPassword)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        success = true,
                        currentPassword = "",
                        newPassword = "",
                        confirmPassword = "",
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(isLoading = false, error = error.message)
                }
        }
    }
}
