package com.ultinizer.app.data.repository

import com.ultinizer.app.data.mapper.toDomain
import com.ultinizer.app.data.remote.api.CategoryApi
import com.ultinizer.app.data.remote.api.TaskApi
import com.ultinizer.app.data.remote.dto.task.*
import com.ultinizer.app.domain.model.*
import com.ultinizer.app.domain.repository.PaginatedTasks
import com.ultinizer.app.domain.repository.TaskFilters
import com.ultinizer.app.domain.repository.TaskRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskApi: TaskApi,
    private val categoryApi: CategoryApi,
) : TaskRepository {

    override suspend fun getTasks(filters: TaskFilters, cursor: String?): Result<PaginatedTasks> {
        return try {
            val response = taskApi.getTasks(
                status = filters.status?.apiValue,
                priority = filters.priority?.apiValue,
                categoryId = filters.categoryId,
                assigneeId = filters.assigneeId,
                search = filters.search,
                dueBefore = filters.dueBefore,
                dueAfter = filters.dueAfter,
                sortBy = filters.sortBy,
                sortOrder = filters.sortOrder,
                cursor = cursor,
                limit = filters.limit,
            )
            if (response.success && response.data != null) {
                Result.success(
                    PaginatedTasks(
                        tasks = response.data.map { it.toDomain() },
                        cursor = response.meta?.cursor,
                        hasMore = response.meta?.hasMore ?: false,
                    )
                )
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to fetch tasks"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTask(taskId: String): Result<HouseholdTask> {
        return try {
            val response = taskApi.getTask(taskId)
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Task not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createTask(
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
        return try {
            val response = taskApi.createTask(
                CreateTaskRequestDto(
                    title = title,
                    description = description,
                    categoryId = categoryId,
                    priority = priority,
                    assignmentType = assignmentType,
                    assigneeIds = assigneeIds,
                    dueDate = dueDate,
                    estimatedMinutes = estimatedMinutes,
                    subtasks = subtasks?.map { CreateSubtaskRequestDto(it) },
                )
            )
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to create task"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    override suspend fun updateTask(taskId: String, updates: Map<String, Any?>): Result<HouseholdTask> {
        return try {
            val request = UpdateTaskRequestDto(
                title = updates["title"] as? String,
                description = updates["description"] as? String,
                categoryId = updates["categoryId"] as? String,
                priority = updates["priority"] as? String,
                status = updates["status"] as? String,
                assignmentType = updates["assignmentType"] as? String,
                assigneeIds = updates["assigneeIds"] as? List<String>,
                dueDate = updates["dueDate"] as? String,
                estimatedMinutes = updates["estimatedMinutes"] as? Int,
                sortOrder = updates["sortOrder"] as? Int,
            )
            val response = taskApi.updateTask(taskId, request)
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to update task"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            val response = taskApi.deleteTask(taskId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to delete task"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateSubtask(
        taskId: String,
        subtaskId: String,
        isCompleted: Boolean,
    ): Result<Subtask> {
        return try {
            val response = taskApi.updateSubtask(
                taskId,
                subtaskId,
                UpdateSubtaskRequestDto(isCompleted = isCompleted),
            )
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to update subtask"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createSubtask(taskId: String, title: String): Result<Subtask> {
        return try {
            val response = taskApi.createSubtask(taskId, CreateSubtaskRequestDto(title))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to create subtask"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSubtask(taskId: String, subtaskId: String): Result<Unit> {
        return try {
            val response = taskApi.deleteSubtask(taskId, subtaskId)
            if (response.success) Result.success(Unit)
            else Result.failure(Exception(response.error?.message ?: "Failed to delete subtask"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCategories(): Result<List<TaskCategory>> {
        return try {
            val response = categoryApi.getCategories()
            if (response.success && response.data != null) {
                Result.success(response.data.map { it.toDomain() })
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to fetch categories"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
