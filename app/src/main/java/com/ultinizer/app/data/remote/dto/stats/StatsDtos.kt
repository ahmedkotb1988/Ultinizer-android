package com.ultinizer.app.data.remote.dto.stats

import kotlinx.serialization.Serializable
import com.ultinizer.app.data.remote.dto.task.TaskDto

@Serializable
data class DashboardStatsDto(
    val todayTasks: List<TaskDto> = emptyList(),
    val overdueTasks: List<TaskDto> = emptyList(),
    val upcomingTasks: List<TaskDto> = emptyList(),
    val recentActivity: List<ActivityItemDto> = emptyList(),
)

@Serializable
data class ActivityItemDto(
    val type: String,
    val description: String,
    val createdAt: String = "",
)

@Serializable
data class StatsOverviewDto(
    val completionRate: Double = 0.0,
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val byCategory: List<CategoryStatDto> = emptyList(),
    val byMember: List<MemberStatDto> = emptyList(),
    val streak: StreakDto = StreakDto(),
    val weeklyTrend: List<WeeklyTrendDto> = emptyList(),
)

@Serializable
data class CategoryStatDto(
    val categoryId: String,
    val categoryName: String,
    val count: Int,
)

@Serializable
data class MemberStatDto(
    val userId: String,
    val displayName: String,
    val total: Int,
    val completed: Int,
)

@Serializable
data class StreakDto(
    val current: Int = 0,
    val longest: Int = 0,
)

@Serializable
data class WeeklyTrendDto(
    val date: String,
    val completed: Int,
    val created: Int,
)
