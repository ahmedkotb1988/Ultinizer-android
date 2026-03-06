package com.ultinizer.app.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.usecase.auth.CreateHouseholdUseCase
import com.ultinizer.app.domain.usecase.auth.JoinHouseholdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class HouseholdMode { CHOOSE, CREATE, JOIN }

data class HouseholdSetupUiState(
    val mode: HouseholdMode = HouseholdMode.CHOOSE,
    val name: String = "",
    val inviteCode: String = "",
    val error: String? = null,
    val isLoading: Boolean = false,
)

sealed interface HouseholdSetupEvent {
    data object NavigateToDashboard : HouseholdSetupEvent
}

@HiltViewModel
class HouseholdSetupViewModel @Inject constructor(
    private val createHouseholdUseCase: CreateHouseholdUseCase,
    private val joinHouseholdUseCase: JoinHouseholdUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HouseholdSetupUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<HouseholdSetupEvent>()
    val events = _events.asSharedFlow()

    fun setMode(mode: HouseholdMode) {
        _state.value = _state.value.copy(mode = mode, error = null)
    }

    fun onNameChange(name: String) {
        _state.value = _state.value.copy(name = name, error = null)
    }

    fun onInviteCodeChange(code: String) {
        _state.value = _state.value.copy(inviteCode = code, error = null)
    }

    fun create() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            createHouseholdUseCase(_state.value.name)
                .onSuccess {
                    _state.value = _state.value.copy(isLoading = false)
                    _events.emit(HouseholdSetupEvent.NavigateToDashboard)
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to create household",
                    )
                }
        }
    }

    fun join() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            joinHouseholdUseCase(_state.value.inviteCode)
                .onSuccess {
                    _state.value = _state.value.copy(isLoading = false)
                    _events.emit(HouseholdSetupEvent.NavigateToDashboard)
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to join household",
                    )
                }
        }
    }
}
