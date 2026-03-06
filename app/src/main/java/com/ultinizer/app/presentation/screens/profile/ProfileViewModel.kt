package com.ultinizer.app.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.data.mapper.toDomain
import com.ultinizer.app.data.remote.api.HouseholdApi
import com.ultinizer.app.data.storage.PreferencesStorage
import com.ultinizer.app.domain.model.Household
import com.ultinizer.app.domain.model.User
import com.ultinizer.app.domain.usecase.auth.DeleteAccountUseCase
import com.ultinizer.app.domain.usecase.auth.GetMeUseCase
import com.ultinizer.app.domain.usecase.auth.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val household: Household? = null,
    val isLoading: Boolean = false,
    val isDeletingAccount: Boolean = false,
)

sealed interface ProfileEvent {
    data object NavigateToLogin : ProfileEvent
    data class ShowSnackbar(val message: String) : ProfileEvent
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getMeUseCase: GetMeUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val householdApi: HouseholdApi,
    private val preferencesStorage: PreferencesStorage,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<ProfileEvent>()
    val events = _events.asSharedFlow()

    val themeMode = preferencesStorage.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "system")

    val biometricEnabled = preferencesStorage.biometricEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            getMeUseCase().onSuccess { result ->
                _state.value = _state.value.copy(
                    user = result.user,
                    household = result.household,
                    isLoading = false,
                )
            }.onFailure {
                Timber.e(it, "Failed to load profile")
                _state.value = _state.value.copy(isLoading = false)
            }

            // Fetch household from API if not already set
            if (_state.value.household == null) {
                try {
                    val response = householdApi.getMyHousehold()
                    if (response.success && response.data != null) {
                        val household = response.data.toDomain()
                        _state.value = _state.value.copy(household = household)
                        preferencesStorage.setCachedHousehold(response.data)
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Failed to load household")
                }
            }
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            preferencesStorage.setThemeMode(mode)
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStorage.setBiometricEnabled(enabled)
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _events.emit(ProfileEvent.NavigateToLogin)
        }
    }

    fun deleteAccount(password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isDeletingAccount = true)
            deleteAccountUseCase(password)
                .onSuccess {
                    _events.emit(ProfileEvent.NavigateToLogin)
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(isDeletingAccount = false)
                    _events.emit(
                        ProfileEvent.ShowSnackbar(
                            error.message ?: "Failed to delete account"
                        )
                    )
                }
        }
    }
}
