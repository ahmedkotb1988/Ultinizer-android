package com.ultinizer.app.data.remote.api

import com.ultinizer.app.data.remote.dto.common.ApiResponseDto
import com.ultinizer.app.data.remote.dto.common.MessageResponseDto
import com.ultinizer.app.data.remote.dto.task.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface TaskApi {

    @GET("api/tasks")
    suspend fun getTasks(
        @Query("status") status: String? = null,
        @Query("priority") priority: String? = null,
        @Query("categoryId") categoryId: String? = null,
        @Query("assigneeId") assigneeId: String? = null,
        @Query("search") search: String? = null,
        @Query("dueBefore") dueBefore: String? = null,
        @Query("dueAfter") dueAfter: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortOrder") sortOrder: String? = null,
        @Query("cursor") cursor: String? = null,
        @Query("limit") limit: Int? = null,
    ): ApiResponseDto<List<TaskDto>>

    @GET("api/tasks/{taskId}")
    suspend fun getTask(@Path("taskId") taskId: String): ApiResponseDto<TaskDto>

    @POST("api/tasks")
    suspend fun createTask(@Body request: CreateTaskRequestDto): ApiResponseDto<TaskDto>

    @PATCH("api/tasks/{taskId}")
    suspend fun updateTask(
        @Path("taskId") taskId: String,
        @Body request: UpdateTaskRequestDto,
    ): ApiResponseDto<TaskDto>

    @DELETE("api/tasks/{taskId}")
    suspend fun deleteTask(@Path("taskId") taskId: String): ApiResponseDto<MessageResponseDto>

    @PUT("api/tasks/reorder")
    suspend fun reorderTasks(@Body request: ReorderTasksRequestDto): ApiResponseDto<MessageResponseDto>

    // Subtasks
    @POST("api/tasks/{taskId}/subtasks")
    suspend fun createSubtask(
        @Path("taskId") taskId: String,
        @Body request: CreateSubtaskRequestDto,
    ): ApiResponseDto<SubtaskDto>

    @PATCH("api/tasks/{taskId}/subtasks/{subtaskId}")
    suspend fun updateSubtask(
        @Path("taskId") taskId: String,
        @Path("subtaskId") subtaskId: String,
        @Body request: UpdateSubtaskRequestDto,
    ): ApiResponseDto<SubtaskDto>

    @DELETE("api/tasks/{taskId}/subtasks/{subtaskId}")
    suspend fun deleteSubtask(
        @Path("taskId") taskId: String,
        @Path("subtaskId") subtaskId: String,
    ): ApiResponseDto<MessageResponseDto>

    // Attachments
    @Multipart
    @POST("api/tasks/{taskId}/attachments")
    suspend fun uploadAttachment(
        @Path("taskId") taskId: String,
        @Part file: MultipartBody.Part,
    ): ApiResponseDto<AttachmentDto>

    @DELETE("api/attachments/{attachmentId}")
    suspend fun deleteAttachment(
        @Path("attachmentId") attachmentId: String,
    ): ApiResponseDto<MessageResponseDto>
}
