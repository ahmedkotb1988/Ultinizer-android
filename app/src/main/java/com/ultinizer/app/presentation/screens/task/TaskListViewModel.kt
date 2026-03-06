package com.ultinizer.app.presentation.screens.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.model.HouseholdTask
import com.ultinizer.app.domain.model.TaskPriority
import com.ultinizer.app.domain.model.TaskStatus
import com.ultinizer.app.domain.repository.TaskFilters
import com.ultinizer.app.domain.usecase.task.GetTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskListUiState(
    val tasks: List<HouseholdTask> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val search: String = "",
    val statusFilter: TaskStatus? = null,
    val priorityFilter: TaskPriority? = null,
    val categoryIdFilter: String? = null,
    val hasMore: Boolean = false,
    val cursor: String? = null,
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TaskListUiState())
    val state = _state.asStateFlow()

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val filters = buildFilters()
            getTasksUseCase(filters)
                .onSuccess { result ->
                    _state.value = _state.value.copy(
                        tasks = result.tasks,
                        isLoading = false,
                        hasMore = result.hasMore,
                        cursor = result.cursor,
                    )
                }
                .onFailure { error ->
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
            val filters = buildFilters()
            getTasksUseCase(filters)
                .onSuccess { result ->
                    _state.value = _state.value.copy(
                        tasks = result.tasks,
                        isRefreshing = false,
                        hasMore = result.hasMore,
                        cursor = result.cursor,
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(isRefreshing = false)
                }
        }
    }

    fun loadMore() {
        if (!_state.value.hasMore || _state.value.isLoading) return
        viewModelScope.launch {
            val filters = buildFilters()
            getTasksUseCase(filters, _state.value.cursor)
                .onSuccess { result ->
                    _state.value = _state.value.copy(
                        tasks = _state.value.tasks + result.tasks,
                        hasMore = result.hasMore,
                        cursor = result.cursor,
                    )
                }
        }
    }

    fun onSearchChange(search: String) {
        _state.value = _state.value.copy(search = search)
        loadTasks()
    }

    fun onStatusFilterChange(status: TaskStatus?) {
        _state.value = _state.value.copy(statusFilter = status)
        loadTasks()
    }

    fun onPriorityFilterChange(priority: TaskPriority?) {
        _state.value = _state.value.copy(priorityFilter = priority)
        loadTasks()
    }

    private fun buildFilters() = TaskFilters(
        status = _state.value.statusFilter,
        priority = _state.value.priorityFilter,
        categoryId = _state.value.categoryIdFilter,
        search = _state.value.search.takeIf { it.isNotBlank() },
    )
}
