package com.ultinizer.app.domain.repository

import com.ultinizer.app.domain.model.DashboardStats
import com.ultinizer.app.domain.model.StatsOverview

interface StatsRepository {
    suspend fun getDashboardStats(): Result<DashboardStats>
    suspend fun getStatsOverview(): Result<StatsOverview>
}
