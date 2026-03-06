package com.ultinizer.app.domain.model

data class Comment(
    val id: String,
    val taskId: String,
    val authorId: String,
    val author: User? = null,
    val content: String,
    val parentId: String? = null,
    val isEdited: Boolean = false,
    val attachments: List<Attachment> = emptyList(),
    val createdAt: String = "",
    val updatedAt: String = "",
)
