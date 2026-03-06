package com.ultinizer.app.domain.usecase.task

import com.ultinizer.app.domain.model.*
import com.ultinizer.app.domain.repository.PaginatedTasks
import com.ultinizer.app.domain.repository.TaskFilters
import com.ultinizer.app.domain.repository.TaskRepository
import com.ultinizer.app.domain.validator.AuthValidator
import javax.inject.Inject

class GetTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(
        filters: TaskFilters = TaskFilters(),
        cursor: String? = null,
    ): Result<PaginatedTasks> = taskRepository.getTasks(filters, cursor)
}

class GetTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(taskId: String): Result<HouseholdTask> =
        taskRepository.getTask(taskId)
}

class CreateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(
        title: String,
        description: String?,
        categoryId: String,
        priority: String,
        assignmentType: String,
        assigneeIds: List<String>,
        dueDate: String?,
        estimatedMinutes: Int?,
        subtasks: List<String>?,
    ): Result<HouseholdTask> {
        AuthValidator.validateTaskTitle(title)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        if (categoryId.isBlank()) {
            return Result.failure(IllegalArgumentException("Please select a category"))
        }
        if (assigneeIds.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please assign at least one person"))
        }
        return taskRepository.createTask(
            title = title.trim(),
            description = description?.trim(),
            categoryId = categoryId,
            priority = priority,
            assignmentType = assignmentType,
            assigneeIds = assigneeIds,
            dueDate = dueDate,
            estimatedMinutes = estimatedMinutes,
            subtasks = subtasks?.filter { it.isNotBlank() },
        )
    }
}

class UpdateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(taskId: String, updates: Map<String, Any?>): Result<HouseholdTask> =
        taskRepository.updateTask(taskId, updates)
}

class DeleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(taskId: String): Result<Unit> =
        taskRepository.deleteTask(taskId)
}

class ToggleSubtaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(
        taskId: String,
        subtaskId: String,
        isCompleted: Boolean,
    ): Result<Subtask> = taskRepository.updateSubtask(taskId, subtaskId, isCompleted)
}

class GetCategoriesUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(): Result<List<TaskCategory>> =
        taskRepository.getCategories()
}
