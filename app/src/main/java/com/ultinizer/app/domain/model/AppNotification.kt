package com.ultinizer.app.domain.model

data class AppNotification(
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

data class NotificationPreferences(
    val userId: String,
    val quietHoursStart: String? = null,
    val quietHoursEnd: String? = null,
    val categoryMutes: List<String> = emptyList(),
    val typeMutes: List<String> = emptyList(),
    val dueSoonMinutes: Int = 60,
)
