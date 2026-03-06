package com.ultinizer.app.data.remote.api

import com.ultinizer.app.data.remote.dto.common.ApiResponseDto
import com.ultinizer.app.data.remote.dto.common.MessageResponseDto
import com.ultinizer.app.data.remote.dto.notification.*
import retrofit2.http.*

interface NotificationApi {

    @GET("api/notifications")
    suspend fun getNotifications(
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
    ): ApiResponseDto<List<NotificationDto>>

    @PATCH("api/notifications/{notificationId}/read")
    suspend fun markAsRead(
        @Path("notificationId") notificationId: String,
    ): ApiResponseDto<MessageResponseDto>

    @POST("api/notifications/read-all")
    suspend fun markAllAsRead(): ApiResponseDto<MessageResponseDto>

    @GET("api/notifications/preferences")
    suspend fun getPreferences(): ApiResponseDto<NotificationPreferencesDto>

    @PUT("api/notifications/preferences")
    suspend fun updatePreferences(
        @Body request: UpdateNotificationPreferencesRequestDto,
    ): ApiResponseDto<NotificationPreferencesDto>
}
