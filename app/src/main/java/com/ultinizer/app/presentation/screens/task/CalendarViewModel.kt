package com.ultinizer.app.presentation.screens.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.model.HouseholdTask
import com.ultinizer.app.domain.repository.TaskFilters
import com.ultinizer.app.domain.usecase.task.GetTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDate
import javax.inject.Inject

data class CalendarUiState(
    val allTasks: List<HouseholdTask> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val isLoading: Boolean = false,
) {
    val tasksForSelectedDate: List<HouseholdTask>
        get() {
            val dateStr = selectedDate.toString()
            return allTasks.filter { task ->
                task.dueDate?.startsWith(dateStr) == true
            }
        }

    val taskDatesWithPriority: Map<String, List<HouseholdTask>>
        get() = allTasks
            .filter { it.dueDate != null }
            .groupBy { it.dueDate!!.substring(0, 10) }
}

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CalendarUiState())
    val state = _state.asStateFlow()

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            Timber.d("CalendarViewModel: loading tasks...")
            getTasksUseCase(TaskFilters(limit = 100))
                .onSuccess { result ->
                    Timber.d("CalendarViewModel: loaded ${result.tasks.size} tasks, ${result.tasks.count { it.dueDate != null }} with due dates")
                    _state.value = _state.value.copy(
                        allTasks = result.tasks,
                        isLoading = false,
                    )
                }
                .onFailure { error ->
                    Timber.e(error, "CalendarViewModel: failed to load tasks")
                    _state.value = _state.value.copy(isLoading = false)
                }
        }
    }

    fun onDateSelected(date: LocalDate) {
        _state.value = _state.value.copy(selectedDate = date)
    }
}
