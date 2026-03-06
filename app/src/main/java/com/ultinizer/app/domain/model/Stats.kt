package com.ultinizer.app.domain.model

data class DashboardStats(
    val todayTasks: List<HouseholdTask> = emptyList(),
    val overdueTasks: List<HouseholdTask> = emptyList(),
    val upcomingTasks: List<HouseholdTask> = emptyList(),
)

data class StatsOverview(
    val completionRate: Double = 0.0,
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val byCategory: List<CategoryStat> = emptyList(),
    val byMember: List<MemberStat> = emptyList(),
    val streak: Streak = Streak(),
    val weeklyTrend: List<WeeklyTrend> = emptyList(),
)

data class CategoryStat(
    val categoryId: String,
    val categoryName: String,
    val count: Int,
)

data class MemberStat(
    val userId: String,
    val displayName: String,
    val total: Int,
    val completed: Int,
) {
    val percentage: Double get() = if (total > 0) (completed.toDouble() / total) * 100 else 0.0
}

data class Streak(
    val current: Int = 0,
    val longest: Int = 0,
)

data class WeeklyTrend(
    val date: String,
    val completed: Int,
    val created: Int,
)
