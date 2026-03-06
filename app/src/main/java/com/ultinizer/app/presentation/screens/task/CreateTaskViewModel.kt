package com.ultinizer.app.presentation.screens.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.model.Household
import com.ultinizer.app.domain.model.TaskCategory
import com.ultinizer.app.domain.model.User
import com.ultinizer.app.domain.usecase.auth.GetMeUseCase
import com.ultinizer.app.domain.usecase.task.CreateTaskUseCase
import com.ultinizer.app.domain.usecase.task.GetCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateTaskUiState(
    val title: String = "",
    val description: String = "",
    val priority: String = "medium",
    val categoryId: String = "",
    val assigneeIds: List<String> = emptyList(),
    val dueDate: String? = null,
    val estimatedMinutes: String = "",
    val subtasks: List<String> = emptyList(),
    val categories: List<TaskCategory> = emptyList(),
    val members: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

sealed interface CreateTaskEvent {
    data object NavigateBack : CreateTaskEvent
}

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getMeUseCase: GetMeUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CreateTaskUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<CreateTaskEvent>()
    val events = _events.asSharedFlow()

    init {
        loadFormData()
    }

    private fun loadFormData() {
        viewModelScope.launch {
            getCategoriesUseCase().onSuccess { categories ->
                _state.value = _state.value.copy(categories = categories)
            }
            getMeUseCase().onSuccess { result ->
                _state.value = _state.value.copy(
                    members = result.household?.members ?: emptyList(),
                )
            }
        }
    }

    fun onTitleChange(title: String) { _state.value = _state.value.copy(title = title, error = null) }
    fun onDescriptionChange(desc: String) { _state.value = _state.value.copy(description = desc) }
    fun onPriorityChange(priority: String) { _state.value = _state.value.copy(priority = priority) }
    fun onCategoryChange(categoryId: String) { _state.value = _state.value.copy(categoryId = categoryId, error = null) }
    fun onDueDateChange(date: String?) { _state.value = _state.value.copy(dueDate = date) }
    fun onEstimatedMinutesChange(mins: String) { _state.value = _state.value.copy(estimatedMinutes = mins) }

    fun toggleAssignee(userId: String) {
        val current = _state.value.assigneeIds
        _state.value = _state.value.copy(
            assigneeIds = if (userId in current) current - userId else current + userId,
            error = null,
        )
    }

    fun addSubtask() {
        _state.value = _state.value.copy(subtasks = _state.value.subtasks + "")
    }

    fun updateSubtask(index: Int, title: String) {
        val updated = _state.value.subtasks.toMutableList()
        updated[index] = title
        _state.value = _state.value.copy(subtasks = updated)
    }

    fun removeSubtask(index: Int) {
        val updated = _state.value.subtasks.toMutableList()
        updated.removeAt(index)
        _state.value = _state.value.copy(subtasks = updated)
    }

    fun submit() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            createTaskUseCase(
                title = _state.value.title,
                description = _state.value.description.takeIf { it.isNotBlank() },
                categoryId = _state.value.categoryId,
                priority = _state.value.priority,
                assignmentType = "individual",
                assigneeIds = _state.value.assigneeIds,
                dueDate = _state.value.dueDate,
                estimatedMinutes = _state.value.estimatedMinutes.toIntOrNull(),
                subtasks = _state.value.subtasks.filter { it.isNotBlank() }.takeIf { it.isNotEmpty() },
            ).onSuccess {
                _state.value = _state.value.copy(isLoading = false)
                _events.emit(CreateTaskEvent.NavigateBack)
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message ?: "Failed to create task",
                )
            }
        }
    }
}
