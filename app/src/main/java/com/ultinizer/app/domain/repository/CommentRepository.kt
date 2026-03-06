package com.ultinizer.app.domain.repository

import com.ultinizer.app.domain.model.Comment

interface CommentRepository {
    suspend fun getComments(taskId: String): Result<List<Comment>>
    suspend fun createComment(taskId: String, content: String, parentId: String?): Result<Comment>
    suspend fun updateComment(taskId: String, commentId: String, content: String): Result<Comment>
    suspend fun deleteComment(taskId: String, commentId: String): Result<Unit>
}
