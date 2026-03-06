package com.ultinizer.app.domain.usecase.comment

import com.ultinizer.app.domain.model.Comment
import com.ultinizer.app.domain.repository.CommentRepository
import javax.inject.Inject

class GetCommentsUseCase @Inject constructor(
    private val commentRepository: CommentRepository,
) {
    suspend operator fun invoke(taskId: String): Result<List<Comment>> =
        commentRepository.getComments(taskId)
}

class CreateCommentUseCase @Inject constructor(
    private val commentRepository: CommentRepository,
) {
    suspend operator fun invoke(
        taskId: String,
        content: String,
        parentId: String?,
    ): Result<Comment> {
        if (content.isBlank()) {
            return Result.failure(IllegalArgumentException("Comment cannot be empty"))
        }
        return commentRepository.createComment(taskId, content.trim(), parentId)
    }
}

class DeleteCommentUseCase @Inject constructor(
    private val commentRepository: CommentRepository,
) {
    suspend operator fun invoke(taskId: String, commentId: String): Result<Unit> =
        commentRepository.deleteComment(taskId, commentId)
}
