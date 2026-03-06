package com.ultinizer.app.domain.repository

import com.ultinizer.app.domain.model.AppNotification
import com.ultinizer.app.domain.model.NotificationPreferences

data class PaginatedNotifications(
    val notifications: List<AppNotification>,
    val cursor: String?,
    val hasMore: Boolean,
)

interface NotificationRepository {
    suspend fun getNotifications(limit: Int? = null, cursor: String? = null): Result<PaginatedNotifications>
    suspend fun markAsRead(notificationId: String): Result<Unit>
    suspend fun markAllAsRead(): Result<Unit>
    suspend fun getPreferences(): Result<NotificationPreferences>
    suspend fun updatePreferences(
        quietHoursStart: String?,
        quietHoursEnd: String?,
        categoryMutes: List<String>?,
        typeMutes: List<String>?,
        dueSoonMinutes: Int?,
    ): Result<NotificationPreferences>
}
