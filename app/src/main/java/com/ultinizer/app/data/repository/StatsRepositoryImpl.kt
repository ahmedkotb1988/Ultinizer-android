package com.ultinizer.app.data.repository

import com.ultinizer.app.data.mapper.toDomain
import com.ultinizer.app.data.remote.api.StatsApi
import com.ultinizer.app.domain.model.DashboardStats
import com.ultinizer.app.domain.model.StatsOverview
import com.ultinizer.app.domain.repository.StatsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRepositoryImpl @Inject constructor(
    private val statsApi: StatsApi,
) : StatsRepository {

    override suspend fun getDashboardStats(): Result<DashboardStats> {
        return try {
            val response = statsApi.getDashboardStats()
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to fetch dashboard stats"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getStatsOverview(): Result<StatsOverview> {
        return try {
            val response = statsApi.getStatsOverview()
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to fetch stats overview"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
