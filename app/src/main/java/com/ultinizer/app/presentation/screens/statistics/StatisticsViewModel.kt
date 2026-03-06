package com.ultinizer.app.presentation.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.model.StatsOverview
import com.ultinizer.app.domain.usecase.profile.GetStatsOverviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatisticsUiState(
    val stats: StatsOverview? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val getStatsOverviewUseCase: GetStatsOverviewUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticsUiState())
    val state = _state.asStateFlow()

    init {
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            getStatsOverviewUseCase()
                .onSuccess { stats ->
                    _state.value = _state.value.copy(stats = stats, isLoading = false)
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(isLoading = false, error = error.message)
                }
        }
    }
}
