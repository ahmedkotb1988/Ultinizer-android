package com.ultinizer.app.data.remote.dto.common

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ApiErrorDto? = null,
    val meta: PaginationMetaDto? = null,
)

@Serializable
data class ApiErrorDto(
    val code: String,
    val message: String,
    val details: kotlinx.serialization.json.JsonElement? = null,
)

@Serializable
data class PaginationMetaDto(
    val limit: Int,
    val cursor: String? = null,
    val hasMore: Boolean,
)

@Serializable
data class MessageResponseDto(
    val message: String,
)
