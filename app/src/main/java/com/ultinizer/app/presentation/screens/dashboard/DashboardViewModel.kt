package com.ultinizer.app.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.model.DashboardStats
import com.ultinizer.app.domain.model.AuthResult
import com.ultinizer.app.domain.usecase.auth.GetMeUseCase
import com.ultinizer.app.domain.usecase.profile.GetDashboardStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class DashboardUiState(
    val userName: String = "",
    val householdName: String = "",
    val avatarUrl: String? = null,
    val stats: DashboardStats? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getMeUseCase: GetMeUseCase,
    private val getDashboardStatsUseCase: GetDashboardStatsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state = _state.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            getMeUseCase().onSuccess { result ->
                _state.value = _state.value.copy(
                    userName = result.user.displayName,
                    householdName = result.household?.name ?: "",
                    avatarUrl = result.user.avatarUrl,
                )
            }.onFailure { error ->
                Timber.e(error, "Failed to fetch user profile")
            }

            getDashboardStatsUseCase().onSuccess { stats ->
                _state.value = _state.value.copy(
                    stats = stats,
                    isLoading = false,
                    error = null,
                )
            }.onFailure { error ->
                Timber.e(error, "Failed to fetch dashboard stats")
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message,
                )
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isRefreshing = true)
            getDashboardStatsUseCase().onSuccess { stats ->
                _state.value = _state.value.copy(stats = stats, isRefreshing = false)
            }.onFailure {
                _state.value = _state.value.copy(isRefreshing = false)
            }
        }
    }

    fun greeting(): String {
        val hour = java.time.LocalTime.now().hour
        return when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
