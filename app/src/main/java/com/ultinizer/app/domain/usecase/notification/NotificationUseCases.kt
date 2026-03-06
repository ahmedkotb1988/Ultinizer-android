package com.ultinizer.app.domain.usecase.notification

import com.ultinizer.app.domain.model.AppNotification
import com.ultinizer.app.domain.repository.NotificationRepository
import com.ultinizer.app.domain.repository.PaginatedNotifications
import javax.inject.Inject

class GetNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
) {
    suspend operator fun invoke(
        limit: Int? = null,
        cursor: String? = null,
    ): Result<PaginatedNotifications> =
        notificationRepository.getNotifications(limit, cursor)
}

class MarkNotificationReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
) {
    suspend operator fun invoke(notificationId: String): Result<Unit> =
        notificationRepository.markAsRead(notificationId)
}

class MarkAllNotificationsReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
) {
    suspend operator fun invoke(): Result<Unit> =
        notificationRepository.markAllAsRead()
}
