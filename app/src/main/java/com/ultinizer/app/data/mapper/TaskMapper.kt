package com.ultinizer.app.data.mapper

import com.ultinizer.app.data.remote.dto.comment.CommentDto
import com.ultinizer.app.data.remote.dto.task.*
import com.ultinizer.app.domain.model.*

fun TaskDto.toDomain(): HouseholdTask = HouseholdTask(
    id = id,
    title = title,
    description = description,
    categoryId = categoryId,
    category = category?.toDomain(),
    priority = TaskPriority.fromApiValue(priority),
    status = TaskStatus.fromApiValue(status),
    assignmentType = AssignmentType.fromApiValue(assignmentType),
    dueDate = dueDate,
    estimatedMinutes = estimatedMinutes,
    householdId = householdId,
    createdById = createdById,
    createdBy = createdBy?.toDomain(),
    assignees = assignees.map { it.toDomain() },
    subtasks = subtasks.map { it.toDomain() },
    attachments = attachments.map { it.toDomain() },
    recurrence = recurrence?.toDomain(),
    isTemplate = isTemplate,
    templateId = templateId,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt,
    completedAt = completedAt,
    verifiedAt = verifiedAt,
    verifiedById = verifiedById,
)

fun TaskCategoryDto.toDomain(): TaskCategory = TaskCategory(
    id = id,
    name = name,
    householdId = householdId,
    isDefault = isDefault,
    color = color,
    icon = icon,
    createdAt = createdAt,
)

fun TaskAssigneeDto.toDomain(): TaskAssignee = TaskAssignee(
    userId = userId,
    taskId = taskId,
    user = user?.toDomain(),
)

fun SubtaskDto.toDomain(): Subtask = Subtask(
    id = id,
    taskId = taskId,
    title = title,
    isCompleted = isCompleted,
    sortOrder = sortOrder,
    createdAt = createdAt,
)

fun AttachmentDto.toDomain(): Attachment = Attachment(
    id = id,
    taskId = taskId,
    commentId = commentId,
    filename = filename,
    originalName = originalName,
    mimeType = mimeType,
    size = size,
    url = url,
    thumbnailUrl = thumbnailUrl,
    uploadedById = uploadedById,
    createdAt = createdAt,
)

fun TaskRecurrenceDto.toDomain(): TaskRecurrence = TaskRecurrence(
    type = RecurrenceType.fromApiValue(type),
    interval = interval,
    daysOfWeek = daysOfWeek,
    dayOfMonth = dayOfMonth,
    cronExpression = cronExpression,
)

fun CommentDto.toDomain(): Comment = Comment(
    id = id,
    taskId = taskId,
    authorId = authorId,
    author = author?.toDomain(),
    content = content,
    parentId = parentId,
    isEdited = isEdited,
    attachments = attachments.map { it.toDomain() },
    createdAt = createdAt,
    updatedAt = updatedAt,
)
