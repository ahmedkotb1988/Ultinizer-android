package com.ultinizer.app.domain.repository

interface ReportRepository {
    suspend fun createReport(
        targetType: String,
        targetId: String,
        reason: String,
        description: String?,
    ): Result<Unit>
}
