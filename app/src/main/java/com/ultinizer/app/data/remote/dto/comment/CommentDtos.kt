package com.ultinizer.app.data.remote.dto.comment

import kotlinx.serialization.Serializable
import com.ultinizer.app.data.remote.dto.auth.UserDto
import com.ultinizer.app.data.remote.dto.task.AttachmentDto

@Serializable
data class CommentDto(
    val id: String,
    val taskId: String,
    val authorId: String,
    val author: UserDto? = null,
    val content: String,
    val parentId: String? = null,
    val isEdited: Boolean = false,
    val attachments: List<AttachmentDto> = emptyList(),
    val seenBy: List<CommentSeenDto> = emptyList(),
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
data class CommentSeenDto(
    val userId: String,
    val commentId: String,
    val seenAt: String = "",
)

@Serializable
data class CreateCommentRequestDto(
    val content: String,
    val parentId: String? = null,
)

@Serializable
data class UpdateCommentRequestDto(
    val content: String,
)
