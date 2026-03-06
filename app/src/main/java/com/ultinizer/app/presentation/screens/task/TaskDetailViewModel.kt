package com.ultinizer.app.presentation.screens.task

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.model.Comment
import com.ultinizer.app.domain.model.HouseholdTask
import com.ultinizer.app.domain.model.TaskStatus
import com.ultinizer.app.data.storage.PreferencesStorage
import com.ultinizer.app.domain.usecase.comment.CreateCommentUseCase
import com.ultinizer.app.domain.usecase.comment.DeleteCommentUseCase
import com.ultinizer.app.domain.usecase.comment.GetCommentsUseCase
import com.ultinizer.app.domain.usecase.comment.ReportCommentUseCase
import com.ultinizer.app.domain.usecase.task.DeleteTaskUseCase
import com.ultinizer.app.domain.usecase.task.GetTaskUseCase
import com.ultinizer.app.domain.usecase.task.ToggleSubtaskUseCase
import com.ultinizer.app.domain.usecase.task.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskDetailUiState(
    val task: HouseholdTask? = null,
    val comments: List<Comment> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val replyTo: Comment? = null,
    val isSubmittingComment: Boolean = false,
    val togglingSubtasks: Set<String> = emptySet(),
    val currentUserId: String? = null,
)

sealed interface TaskDetailEvent {
    data object NavigateBack : TaskDetailEvent
    data class ShowToast(val message: String) : TaskDetailEvent
}

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTaskUseCase: GetTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val toggleSubtaskUseCase: ToggleSubtaskUseCase,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val createCommentUseCase: CreateCommentUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val reportCommentUseCase: ReportCommentUseCase,
    private val preferencesStorage: PreferencesStorage,
) : ViewModel() {

    private val taskId: String = savedStateHandle["id"] ?: ""

    private val _state = MutableStateFlow(TaskDetailUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<TaskDetailEvent>()
    val events = _events.asSharedFlow()

    init {
        loadTask()
        loadComments()
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            val user = preferencesStorage.getCachedUser()
            _state.value = _state.value.copy(currentUserId = user?.id)
        }
    }

    fun loadTask() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            getTaskUseCase(taskId)
                .onSuccess { task ->
                    _state.value = _state.value.copy(task = task, isLoading = false)
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(isLoading = false, error = error.message)
                }
        }
    }

    private fun loadComments() {
        viewModelScope.launch {
            getCommentsUseCase(taskId).onSuccess { comments ->
                _state.value = _state.value.copy(comments = comments)
            }
        }
    }

    fun onStatusChange(status: TaskStatus) {
        viewModelScope.launch {
            updateTaskUseCase(taskId, mapOf("status" to status.apiValue))
                .onSuccess { task ->
                    _state.value = _state.value.copy(task = task)
                }
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            deleteTaskUseCase(taskId)
                .onSuccess {
                    _events.emit(TaskDetailEvent.NavigateBack)
                }
                .onFailure { error ->
                    _events.emit(TaskDetailEvent.ShowToast(error.message ?: "Failed to delete"))
                }
        }
    }

    fun toggleSubtask(subtaskId: String, isCompleted: Boolean) {
        if (subtaskId in _state.value.togglingSubtasks) return
        viewModelScope.launch {
            _state.value = _state.value.copy(
                togglingSubtasks = _state.value.togglingSubtasks + subtaskId,
            )
            toggleSubtaskUseCase(taskId, subtaskId, !isCompleted)
                .onSuccess {
                    loadTask()
                }
            _state.value = _state.value.copy(
                togglingSubtasks = _state.value.togglingSubtasks - subtaskId,
            )
        }
    }

    fun setReplyTo(comment: Comment?) {
        _state.value = _state.value.copy(replyTo = comment)
    }

    fun submitComment(content: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isSubmittingComment = true)
            createCommentUseCase(taskId, content, _state.value.replyTo?.id)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmittingComment = false,
                        replyTo = null,
                    )
                    loadComments()
                }
                .onFailure {
                    _state.value = _state.value.copy(isSubmittingComment = false)
                }
        }
    }

    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            deleteCommentUseCase(taskId, commentId).onSuccess {
                loadComments()
            }
        }
    }

    fun reportComment(commentId: String, reason: String, description: String?) {
        viewModelScope.launch {
            reportCommentUseCase(commentId, reason, description)
                .onSuccess {
                    _events.emit(
                        TaskDetailEvent.ShowToast(
                            "Report submitted. We'll review this within 24 hours."
                        )
                    )
                }
                .onFailure { error ->
                    _events.emit(
                        TaskDetailEvent.ShowToast(
                            error.message ?: "Failed to submit report"
                        )
                    )
                }
        }
    }
}
