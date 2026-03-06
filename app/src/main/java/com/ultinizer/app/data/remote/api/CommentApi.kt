package com.ultinizer.app.data.remote.api

import com.ultinizer.app.data.remote.dto.comment.*
import com.ultinizer.app.data.remote.dto.common.ApiResponseDto
import com.ultinizer.app.data.remote.dto.common.MessageResponseDto
import retrofit2.http.*

interface CommentApi {

    @GET("api/tasks/{taskId}/comments")
    suspend fun getComments(@Path("taskId") taskId: String): ApiResponseDto<List<CommentDto>>

    @POST("api/tasks/{taskId}/comments")
    suspend fun createComment(
        @Path("taskId") taskId: String,
        @Body request: CreateCommentRequestDto,
    ): ApiResponseDto<CommentDto>

    @PATCH("api/tasks/{taskId}/comments/{commentId}")
    suspend fun updateComment(
        @Path("taskId") taskId: String,
        @Path("commentId") commentId: String,
        @Body request: UpdateCommentRequestDto,
    ): ApiResponseDto<CommentDto>

    @DELETE("api/tasks/{taskId}/comments/{commentId}")
    suspend fun deleteComment(
        @Path("taskId") taskId: String,
        @Path("commentId") commentId: String,
    ): ApiResponseDto<MessageResponseDto>

    @POST("api/tasks/{taskId}/comments/{commentId}/seen")
    suspend fun markCommentSeen(
        @Path("taskId") taskId: String,
        @Path("commentId") commentId: String,
    ): ApiResponseDto<MessageResponseDto>
}
