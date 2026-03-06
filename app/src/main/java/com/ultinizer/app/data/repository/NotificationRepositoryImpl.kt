package com.ultinizer.app.data.repository

import com.ultinizer.app.data.mapper.toDomain
import com.ultinizer.app.data.remote.api.NotificationApi
import com.ultinizer.app.data.remote.dto.notification.UpdateNotificationPreferencesRequestDto
import com.ultinizer.app.domain.model.AppNotification
import com.ultinizer.app.domain.model.NotificationPreferences
import com.ultinizer.app.domain.repository.NotificationRepository
import com.ultinizer.app.domain.repository.PaginatedNotifications
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val notificationApi: NotificationApi,
) : NotificationRepository {

    override suspend fun getNotifications(
        limit: Int?,
        cursor: String?,
    ): Result<PaginatedNotifications> {
        return try {
            val response = notificationApi.getNotifications(limit, cursor)
            if (response.success && response.data != null) {
                Result.success(
                    PaginatedNotifications(
                        notifications = response.data.map { it.toDomain() },
                        cursor = response.meta?.cursor,
                        hasMore = response.meta?.hasMore ?: false,
                    )
                )
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to fetch notifications"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            val response = notificationApi.markAsRead(notificationId)
            if (response.success) Result.success(Unit)
            else Result.failure(Exception(response.error?.message ?: "Failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAllAsRead(): Result<Unit> {
        return try {
            val response = notificationApi.markAllAsRead()
            if (response.success) Result.success(Unit)
            else Result.failure(Exception(response.error?.message ?: "Failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPreferences(): Result<NotificationPreferences> {
        return try {
            val response = notificationApi.getPreferences()
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to fetch preferences"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePreferences(
        quietHoursStart: String?,
        quietHoursEnd: String?,
        categoryMutes: List<String>?,
        typeMutes: List<String>?,
        dueSoonMinutes: Int?,
    ): Result<NotificationPreferences> {
        return try {
            val response = notificationApi.updatePreferences(
                UpdateNotificationPreferencesRequestDto(
                    quietHoursStart, quietHoursEnd, categoryMutes, typeMutes, dueSoonMinutes,
                )
            )
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to update preferences"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
