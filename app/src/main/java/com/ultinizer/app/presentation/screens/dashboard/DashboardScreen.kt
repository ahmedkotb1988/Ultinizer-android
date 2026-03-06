package com.ultinizer.app.presentation.screens.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultinizer.app.presentation.components.*
import com.ultinizer.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToTaskDetail: (String) -> Unit,
    onNavigateToCreateTask: () -> Unit,
    onNavigateToTaskList: () -> Unit,
    onNavigateToProfile: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 100.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${viewModel.greeting()},",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = state.userName,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (state.householdName.isNotBlank()) {
                            Text(
                                text = state.householdName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Magenta500,
                            )
                        }
                    }
                    AvatarImage(
                        uri = state.avatarUrl,
                        name = state.userName,
                        size = AvatarSize.LG,
                        modifier = Modifier.clickable(onClick = onNavigateToProfile),
                    )
                }

                if (state.isLoading && state.stats == null) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        TaskCardSkeleton()
                        TaskCardSkeleton()
                        TaskCardSkeleton()
                    }
                } else {
                    val stats = state.stats

                    // Overdue section
                    if (stats != null && stats.overdueTasks.isNotEmpty()) {
                        SectionHeader(
                            icon = Icons.Outlined.Error,
                            title = "Overdue (${stats.overdueTasks.size})",
                            titleColor = Red500,
                            iconTint = Red500,
                        )
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            stats.overdueTasks.take(3).forEach { task ->
                                TaskCard(
                                    task = task,
                                    onClick = { onNavigateToTaskDetail(task.id) },
                                )
                            }
                        }
                    }

                    // Today section
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Today,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Magenta500,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.labelMedium,
                            color = Magenta500,
                            modifier = Modifier.clickable(onClick = onNavigateToTaskList),
                        )
                    }

                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        if (stats != null && stats.todayTasks.isNotEmpty()) {
                            stats.todayTasks.forEach { task ->
                                TaskCard(
                                    task = task,
                                    onClick = { onNavigateToTaskDetail(task.id) },
                                )
                            }
                        } else if (stats != null) {
                            UltinizerCard {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(32.dp),
                                        tint = Green500,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "All caught up for today!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }

                    // Upcoming section
                    if (stats != null && stats.upcomingTasks.isNotEmpty()) {
                        SectionHeader(
                            icon = Icons.Outlined.AccessTime,
                            title = "Upcoming This Week",
                            titleColor = MaterialTheme.colorScheme.onBackground,
                            iconTint = Blue500,
                        )
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            stats.upcomingTasks.take(5).forEach { task ->
                                TaskCard(
                                    task = task,
                                    onClick = { onNavigateToTaskDetail(task.id) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // FAB
        UltinizerFAB(
            onClick = onNavigateToCreateTask,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 96.dp),
        )
    }
}

@Composable
private fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    titleColor: androidx.compose.ui.graphics.Color,
    iconTint: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = iconTint,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = titleColor,
        )
    }
}
