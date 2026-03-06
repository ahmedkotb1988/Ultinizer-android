package com.ultinizer.app.data.remote.dto.task

import kotlinx.serialization.Serializable
import com.ultinizer.app.data.remote.dto.auth.UserDto

@Serializable
data class TaskCategoryDto(
    val id: String,
    val name: String,
    val householdId: String,
    val isDefault: Boolean = false,
    val color: String? = null,
    val icon: String? = null,
    val createdAt: String = "",
)

@Serializable
data class TaskAssigneeDto(
    val userId: String,
    val taskId: String,
    val user: UserDto? = null,
)

@Serializable
data class SubtaskDto(
    val id: String,
    val taskId: String,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: String = "",
)

@Serializable
data class AttachmentDto(
    val id: String,
    val taskId: String,
    val commentId: String? = null,
    val filename: String,
    val originalName: String,
    val mimeType: String,
    val size: Long,
    val url: String,
    val thumbnailUrl: String? = null,
    val uploadedById: String,
    val createdAt: String = "",
)

@Serializable
data class TaskRecurrenceDto(
    val type: String,
    val interval: Int = 1,
    val daysOfWeek: List<Int>? = null,
    val dayOfMonth: Int? = null,
    val cronExpression: String? = null,
)

@Serializable
data class TaskDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val categoryId: String,
    val category: TaskCategoryDto? = null,
    val priority: String = "medium",
    val status: String = "todo",
    val assignmentType: String = "individual",
    val dueDate: String? = null,
    val estimatedMinutes: Int? = null,
    val householdId: String,
    val createdById: String,
    val createdBy: UserDto? = null,
    val assignees: List<TaskAssigneeDto> = emptyList(),
    val subtasks: List<SubtaskDto> = emptyList(),
    val attachments: List<AttachmentDto> = emptyList(),
    val recurrence: TaskRecurrenceDto? = null,
    val isTemplate: Boolean = false,
    val templateId: String? = null,
    val sortOrder: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = "",
    val completedAt: String? = null,
    val verifiedAt: String? = null,
    val verifiedById: String? = null,
)

@Serializable
data class CreateTaskRequestDto(
    val title: String,
    val description: String? = null,
    val categoryId: String,
    val priority: String = "medium",
    val assignmentType: String = "individual",
    val assigneeIds: List<String>,
    val dueDate: String? = null,
    val estimatedMinutes: Int? = null,
    val isTemplate: Boolean = false,
    val templateId: String? = null,
    val recurrence: TaskRecurrenceDto? = null,
    val subtasks: List<CreateSubtaskRequestDto>? = null,
)

@Serializable
data class CreateSubtaskRequestDto(
    val title: String,
)

@Serializable
data class UpdateTaskRequestDto(
    val title: String? = null,
    val description: String? = null,
    val categoryId: String? = null,
    val priority: String? = null,
    val status: String? = null,
    val assignmentType: String? = null,
    val assigneeIds: List<String>? = null,
    val dueDate: String? = null,
    val estimatedMinutes: Int? = null,
    val sortOrder: Int? = null,
    val isTemplate: Boolean? = null,
    val recurrence: TaskRecurrenceDto? = null,
)

@Serializable
data class UpdateSubtaskRequestDto(
    val title: String? = null,
    val isCompleted: Boolean? = null,
    val sortOrder: Int? = null,
)

@Serializable
data class ReorderTasksRequestDto(
    val tasks: List<ReorderItemDto>,
)

@Serializable
data class ReorderItemDto(
    val id: String,
    val sortOrder: Int,
)
