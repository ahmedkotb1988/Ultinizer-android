package com.ultinizer.app.domain.usecase.comment

import com.ultinizer.app.domain.repository.ReportRepository
import javax.inject.Inject

class ReportCommentUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
) {
    suspend operator fun invoke(
        commentId: String,
        reason: String,
        description: String?,
    ): Result<Unit> {
        return reportRepository.createReport(
            targetType = "comment",
            targetId = commentId,
            reason = reason,
            description = description,
        )
    }
}
