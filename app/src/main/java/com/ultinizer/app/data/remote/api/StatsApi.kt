package com.ultinizer.app.data.remote.api

import com.ultinizer.app.data.remote.dto.common.ApiResponseDto
import com.ultinizer.app.data.remote.dto.stats.*
import retrofit2.http.GET

interface StatsApi {

    @GET("api/stats/dashboard")
    suspend fun getDashboardStats(): ApiResponseDto<DashboardStatsDto>

    @GET("api/stats/overview")
    suspend fun getStatsOverview(): ApiResponseDto<StatsOverviewDto>
}
