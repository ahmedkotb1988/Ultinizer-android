package com.ultinizer.app.domain.repository

import com.ultinizer.app.domain.model.*

data class TaskFilters(
    val status: TaskStatus? = null,
    val priority: TaskPriority? = null,
    val categoryId: String? = null,
    val assigneeId: String? = null,
    val search: String? = null,
    val dueBefore: String? = null,
    val dueAfter: String? = null,
    val sortBy: String? = null,
    val sortOrder: String? = null,
    val limit: Int? = null,
)

data class PaginatedTasks(
    val tasks: List<HouseholdTask>,
    val cursor: String?,
    val hasMore: Boolean,
)

interface TaskRepository {
    suspend fun getTasks(filters: TaskFilters, cursor: String? = null): Result<PaginatedTasks>
    suspend fun getTask(taskId: String): Result<HouseholdTask>
    suspend fun createTask(
        title: String,
        description: String?,
        categoryId: String,
        priority: String,
        assignmentType: String,
        assigneeIds: List<String>,
        dueDate: String?,
        estimatedMinutes: Int?,
        subtasks: List<String>?,
    ): Result<HouseholdTask>
    suspend fun updateTask(taskId: String, updates: Map<String, Any?>): Result<HouseholdTask>
    suspend fun deleteTask(taskId: String): Result<Unit>
    suspend fun updateSubtask(taskId: String, subtaskId: String, isCompleted: Boolean): Result<Subtask>
    suspend fun createSubtask(taskId: String, title: String): Result<Subtask>
    suspend fun deleteSubtask(taskId: String, subtaskId: String): Result<Unit>
    suspend fun getCategories(): Result<List<TaskCategory>>
}
