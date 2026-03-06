package com.ultinizer.app.data.mapper

import com.ultinizer.app.data.remote.dto.notification.NotificationDto
import com.ultinizer.app.data.remote.dto.notification.NotificationPreferencesDto
import com.ultinizer.app.domain.model.AppNotification
import com.ultinizer.app.domain.model.NotificationPreferences

fun NotificationDto.toDomain(): AppNotification = AppNotification(
    id = id,
    userId = userId,
    type = type,
    title = title,
    body = body,
    taskId = taskId,
    commentId = commentId,
    isRead = isRead,
    createdAt = createdAt,
)

fun NotificationPreferencesDto.toDomain(): NotificationPreferences = NotificationPreferences(
    userId = userId,
    quietHoursStart = quietHoursStart,
    quietHoursEnd = quietHoursEnd,
    categoryMutes = categoryMutes,
    typeMutes = typeMutes,
    dueSoonMinutes = dueSoonMinutes,
)
