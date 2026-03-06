package com.ultinizer.app.domain.usecase.profile

import com.ultinizer.app.domain.model.StatsOverview
import com.ultinizer.app.domain.model.DashboardStats
import com.ultinizer.app.domain.repository.StatsRepository
import javax.inject.Inject

class GetDashboardStatsUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    suspend operator fun invoke(): Result<DashboardStats> =
        statsRepository.getDashboardStats()
}

class GetStatsOverviewUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    suspend operator fun invoke(): Result<StatsOverview> =
        statsRepository.getStatsOverview()
}
