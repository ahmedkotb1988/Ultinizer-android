package com.ultinizer.app.data.remote.dto.notification

import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    val id: String,
    val userId: String,
    val type: String,
    val title: String,
    val body: String,
    val taskId: String? = null,
    val commentId: String? = null,
    val isRead: Boolean = false,
    val createdAt: String = "",
)

@Serializable
data class NotificationPreferencesDto(
    val userId: String,
    val quietHoursStart: String? = null,
    val quietHoursEnd: String? = null,
    val categoryMutes: List<String> = emptyList(),
    val typeMutes: List<String> = emptyList(),
    val dueSoonMinutes: Int = 60,
)

@Serializable
data class UpdateNotificationPreferencesRequestDto(
    val quietHoursStart: String? = null,
    val quietHoursEnd: String? = null,
    val categoryMutes: List<String>? = null,
    val typeMutes: List<String>? = null,
    val dueSoonMinutes: Int? = null,
)
