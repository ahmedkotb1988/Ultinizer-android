package com.ultinizer.app.presentation.screens.profile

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

data class EditProfileUiState(
    val displayName: String = "",
    val roleLabel: String = "",
    val error: String? = null,
    val isLoading: Boolean = false,
    val isInitialized: Boolean = false,
)

sealed interface EditProfileEvent {
    data object SavedSuccessfully : EditProfileEvent
}

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EditProfileUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<EditProfileEvent>()
    val events = _events.asSharedFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            authRepository.getMe()
                .onSuccess { result ->
                    _state.value = _state.value.copy(
                        displayName = result.user.displayName,
                        roleLabel = result.user.roleLabel ?: "",
                        isInitialized = true,
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        error = error.message ?: "Failed to load profile",
                        isInitialized = true,
                    )
                }
        }
    }

    fun onDisplayNameChange(name: String) {
        _state.value = _state.value.copy(displayName = name, error = null)
    }

    fun onRoleLabelChange(label: String) {
        _state.value = _state.value.copy(roleLabel = label, error = null)
    }

    fun save() {
        val displayName = _state.value.displayName.trim()
        if (displayName.isBlank()) {
            _state.value = _state.value.copy(error = "Display name is required")
            return
        }
        if (displayName.length < 2) {
            _state.value = _state.value.copy(error = "Display name must be at least 2 characters")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            authRepository.updateProfile(
                displayName = displayName,
                roleLabel = _state.value.roleLabel.ifBlank { null },
            ).onSuccess {
                _state.value = _state.value.copy(isLoading = false)
                _events.emit(EditProfileEvent.SavedSuccessfully)
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message ?: "Failed to update profile",
                )
            }
        }
    }
}
