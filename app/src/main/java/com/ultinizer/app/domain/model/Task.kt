package com.ultinizer.app.domain.model

data class HouseholdTask(
    val id: String,
    val title: String,
    val description: String? = null,
    val categoryId: String,
    val category: TaskCategory? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val assignmentType: AssignmentType = AssignmentType.INDIVIDUAL,
    val dueDate: String? = null,
    val estimatedMinutes: Int? = null,
    val householdId: String,
    val createdById: String,
    val createdBy: User? = null,
    val assignees: List<TaskAssignee> = emptyList(),
    val subtasks: List<Subtask> = emptyList(),
    val attachments: List<Attachment> = emptyList(),
    val recurrence: TaskRecurrence? = null,
    val isTemplate: Boolean = false,
    val templateId: String? = null,
    val sortOrder: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = "",
    val completedAt: String? = null,
    val verifiedAt: String? = null,
    val verifiedById: String? = null,
) {
    val isOverdue: Boolean
        get() {
            if (dueDate == null) return false
            if (status == TaskStatus.DONE || status == TaskStatus.VERIFIED) return false
            return try {
                val due = java.time.Instant.parse(dueDate)
                due.isBefore(java.time.Instant.now())
            } catch (_: Exception) {
                false
            }
        }

    val completedSubtasks: Int get() = subtasks.count { it.isCompleted }
    val totalSubtasks: Int get() = subtasks.size
}

data class TaskAssignee(
    val userId: String,
    val taskId: String,
    val user: User? = null,
)

data class Subtask(
    val id: String,
    val taskId: String,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: String = "",
)

data class TaskCategory(
    val id: String,
    val name: String,
    val householdId: String,
    val isDefault: Boolean = false,
    val color: String? = null,
    val icon: String? = null,
    val createdAt: String = "",
)

data class Attachment(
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

data class TaskRecurrence(
    val type: RecurrenceType,
    val interval: Int = 1,
    val daysOfWeek: List<Int>? = null,
    val dayOfMonth: Int? = null,
    val cronExpression: String? = null,
)

enum class TaskPriority(val apiValue: String) {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high"),
    URGENT("urgent");

    companion object {
        fun fromApiValue(value: String): TaskPriority =
            entries.find { it.apiValue == value } ?: MEDIUM
    }
}

enum class TaskStatus(val apiValue: String) {
    TODO("todo"),
    IN_PROGRESS("in_progress"),
    DONE("done"),
    VERIFIED("verified");

    companion object {
        fun fromApiValue(value: String): TaskStatus =
            entries.find { it.apiValue == value } ?: TODO
    }
}

enum class AssignmentType(val apiValue: String) {
    INDIVIDUAL("individual"),
    SHARED("shared");

    companion object {
        fun fromApiValue(value: String): AssignmentType =
            entries.find { it.apiValue == value } ?: INDIVIDUAL
    }
}

enum class RecurrenceType(val apiValue: String) {
    DAILY("daily"),
    WEEKLY("weekly"),
    BIWEEKLY("biweekly"),
    MONTHLY("monthly"),
    CUSTOM("custom");

    companion object {
        fun fromApiValue(value: String): RecurrenceType =
            entries.find { it.apiValue == value } ?: DAILY
    }
}
