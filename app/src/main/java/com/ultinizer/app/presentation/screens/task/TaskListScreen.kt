package com.ultinizer.app.presentation.screens.task

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultinizer.app.domain.model.TaskPriority
import com.ultinizer.app.domain.model.TaskStatus
import com.ultinizer.app.presentation.components.*
import com.ultinizer.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    onNavigateToTaskDetail: (String) -> Unit,
    onNavigateToCreateTask: () -> Unit,
    viewModel: TaskListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Detect scroll to end for pagination
    LaunchedEffect(listState.canScrollForward) {
        if (!listState.canScrollForward && state.hasMore) {
            viewModel.loadMore()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search bar
            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                placeholder = { Text("Search tasks...") },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = "Search", tint = Gray400)
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Magenta500,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )

            // Filter chips
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.statusFilter == null,
                    onClick = { viewModel.onStatusFilterChange(null) },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Magenta500.copy(alpha = 0.1f),
                        selectedLabelColor = Magenta500,
                    ),
                )
                TaskStatus.entries.forEach { status ->
                    FilterChip(
                        selected = state.statusFilter == status,
                        onClick = {
                            viewModel.onStatusFilterChange(
                                if (state.statusFilter == status) null else status
                            )
                        },
                        label = {
                            Text(
                                when (status) {
                                    TaskStatus.TODO -> "To Do"
                                    TaskStatus.IN_PROGRESS -> "In Progress"
                                    TaskStatus.DONE -> "Done"
                                    TaskStatus.VERIFIED -> "Verified"
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Magenta500.copy(alpha = 0.1f),
                            selectedLabelColor = Magenta500,
                        ),
                    )
                }
            }

            // Task list
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.weight(1f),
            ) {
                if (state.isLoading) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        repeat(5) {
                            TaskCardSkeleton()
                        }
                    }
                } else if (state.tasks.isEmpty()) {
                    EmptyState(
                        icon = Icons.Filled.CheckBox,
                        title = "No tasks found",
                        description = "Create a task to get started",
                        actionTitle = "Create Task",
                        onAction = onNavigateToCreateTask,
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 8.dp,
                            bottom = 100.dp,
                        ),
                    ) {
                        items(state.tasks, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                onClick = { onNavigateToTaskDetail(task.id) },
                            )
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
