package com.ultinizer.app.data.mapper

import com.ultinizer.app.data.remote.dto.stats.*
import com.ultinizer.app.domain.model.*

fun DashboardStatsDto.toDomain(): DashboardStats = DashboardStats(
    todayTasks = todayTasks.map { it.toDomain() },
    overdueTasks = overdueTasks.map { it.toDomain() },
    upcomingTasks = upcomingTasks.map { it.toDomain() },
)

fun StatsOverviewDto.toDomain(): StatsOverview = StatsOverview(
    completionRate = completionRate,
    totalTasks = totalTasks,
    completedTasks = completedTasks,
    byCategory = byCategory.map { it.toDomain() },
    byMember = byMember.map { it.toDomain() },
    streak = streak.toDomain(),
    weeklyTrend = weeklyTrend.map { it.toDomain() },
)

fun CategoryStatDto.toDomain(): CategoryStat = CategoryStat(
    categoryId = categoryId,
    categoryName = categoryName,
    count = count,
)

fun MemberStatDto.toDomain(): MemberStat = MemberStat(
    userId = userId,
    displayName = displayName,
    total = total,
    completed = completed,
)

fun StreakDto.toDomain(): Streak = Streak(
    current = current,
    longest = longest,
)

fun WeeklyTrendDto.toDomain(): WeeklyTrend = WeeklyTrend(
    date = date,
    completed = completed,
    created = created,
)
