package com.ultinizer.app.data.remote.dto.report

import kotlinx.serialization.Serializable

@Serializable
data class CreateReportRequestDto(
    val targetType: String,
    val targetId: String,
    val reason: String,
    val description: String? = null,
)

@Serializable
data class ReportResponseDto(
    val id: String,
    val targetType: String,
    val targetId: String,
    val reason: String,
    val description: String? = null,
    val status: String = "",
    val createdAt: String = "",
)
