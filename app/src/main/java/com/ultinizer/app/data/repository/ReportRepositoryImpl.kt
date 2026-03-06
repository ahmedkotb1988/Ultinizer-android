package com.ultinizer.app.data.repository

import com.ultinizer.app.data.remote.api.ReportApi
import com.ultinizer.app.data.remote.dto.report.CreateReportRequestDto
import com.ultinizer.app.domain.repository.ReportRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val reportApi: ReportApi,
) : ReportRepository {

    override suspend fun createReport(
        targetType: String,
        targetId: String,
        reason: String,
        description: String?,
    ): Result<Unit> {
        return try {
            val response = reportApi.createReport(
                CreateReportRequestDto(targetType, targetId, reason, description)
            )
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to submit report"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
