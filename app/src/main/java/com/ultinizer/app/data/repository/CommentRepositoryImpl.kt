package com.ultinizer.app.data.repository

import com.ultinizer.app.data.mapper.toDomain
import com.ultinizer.app.data.remote.api.CommentApi
import com.ultinizer.app.data.remote.dto.comment.CreateCommentRequestDto
import com.ultinizer.app.data.remote.dto.comment.UpdateCommentRequestDto
import com.ultinizer.app.domain.model.Comment
import com.ultinizer.app.domain.repository.CommentRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommentRepositoryImpl @Inject constructor(
    private val commentApi: CommentApi,
) : CommentRepository {

    override suspend fun getComments(taskId: String): Result<List<Comment>> {
        return try {
            val response = commentApi.getComments(taskId)
            if (response.success && response.data != null) {
                Result.success(response.data.map { it.toDomain() })
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to fetch comments"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createComment(
        taskId: String,
        content: String,
        parentId: String?,
    ): Result<Comment> {
        return try {
            val response = commentApi.createComment(
                taskId,
                CreateCommentRequestDto(content, parentId),
            )
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to create comment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateComment(
        taskId: String,
        commentId: String,
        content: String,
    ): Result<Comment> {
        return try {
            val response = commentApi.updateComment(
                taskId,
                commentId,
                UpdateCommentRequestDto(content),
            )
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to update comment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteComment(taskId: String, commentId: String): Result<Unit> {
        return try {
            val response = commentApi.deleteComment(taskId, commentId)
            if (response.success) Result.success(Unit)
            else Result.failure(Exception(response.error?.message ?: "Failed to delete comment"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
