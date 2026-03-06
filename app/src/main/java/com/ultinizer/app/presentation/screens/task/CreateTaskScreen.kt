package com.ultinizer.app.presentation.screens.task

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultinizer.app.presentation.components.*
import com.ultinizer.app.presentation.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.*

@Composable
fun CreateTaskScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateTaskViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                CreateTaskEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    val priorities = listOf(
        Triple("low", "Low", Blue500),
        Triple("medium", "Medium", Yellow500),
        Triple("high", "High", Orange500),
        Triple("urgent", "Urgent", Red500),
    )

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Filled.Close, "Close", tint = Gray400)
                }
                Text(
                    "New Task",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.width(48.dp))
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            if (state.error != null) {
                ErrorBanner(message = state.error!!)
                Spacer(Modifier.height(12.dp))
            }

            // Title
            UltinizerTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                label = "Title",
                placeholder = "What needs to be done?",
            )

            // Description
            UltinizerTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                label = "Description (optional)",
                placeholder = "Add details...",
                singleLine = false,
                minLines = 3,
            )

            // Priority
            Text("Priority", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                priorities.forEach { (value, label, color) ->
                    val selected = state.priority == value
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (selected) Magenta500 else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(12.dp),
                            )
                            .background(
                                if (selected) Magenta500.copy(alpha = 0.08f) else androidx.compose.ui.graphics.Color.Transparent,
                                RoundedCornerShape(12.dp),
                            )
                            .clickable { viewModel.onPriorityChange(value) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(color, CircleShape),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = if (selected) Magenta500 else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Category
            Text("Category", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.categories.forEach { cat ->
                    val selected = state.categoryId == cat.id
                    Surface(
                        modifier = Modifier.clickable { viewModel.onCategoryChange(cat.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Magenta500.copy(alpha = 0.08f) else androidx.compose.ui.graphics.Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (selected) Magenta500 else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Text(
                            cat.name,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = if (selected) Magenta500 else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Assignees
            Text("Assign To", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.members.forEach { member ->
                    val selected = member.id in state.assigneeIds
                    Surface(
                        modifier = Modifier.clickable { viewModel.toggleAssignee(member.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Magenta500.copy(alpha = 0.08f) else androidx.compose.ui.graphics.Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (selected) Magenta500 else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Text(
                            member.displayName,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = if (selected) Magenta500 else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Due date
            Text("Due Date (optional)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .clickable {
                        val now = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        val ldt = LocalDateTime.of(year, month + 1, day, hour, minute)
                                        val iso = ldt.atZone(ZoneId.systemDefault()).toInstant().toString()
                                        viewModel.onDueDateChange(iso)
                                    },
                                    now.get(Calendar.HOUR_OF_DAY),
                                    now.get(Calendar.MINUTE),
                                    false,
                                ).show()
                            },
                            now.get(Calendar.YEAR),
                            now.get(Calendar.MONTH),
                            now.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = "Select due date", modifier = Modifier.size(18.dp), tint = Gray400)
                Spacer(Modifier.width(8.dp))
                Text(
                    state.dueDate?.let {
                        try {
                            val instant = Instant.parse(it)
                            val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a")
                            instant.atZone(ZoneId.systemDefault()).format(formatter)
                        } catch (_: Exception) { "Set due date" }
                    } ?: "Set due date",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (state.dueDate != null) MaterialTheme.colorScheme.onSurface else Gray400,
                )
                if (state.dueDate != null) {
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { viewModel.onDueDateChange(null) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Filled.Cancel, "Clear", tint = Gray400, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Subtasks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Subtasks", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(onClick = viewModel::addSubtask) {
                    Icon(Icons.Outlined.AddCircleOutline, "Add subtask", tint = Magenta500)
                }
            }
            state.subtasks.forEachIndexed { index, title ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    Icon(Icons.Outlined.DragIndicator, contentDescription = "Reorder subtask", tint = Gray400, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { viewModel.updateSubtask(index, it) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Subtask ${index + 1}") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                    )
                    IconButton(onClick = { viewModel.removeSubtask(index) }) {
                        Icon(Icons.Filled.Cancel, "Remove", tint = Red500, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Estimated time
            UltinizerTextField(
                value = state.estimatedMinutes,
                onValueChange = viewModel::onEstimatedMinutesChange,
                label = "Estimated Time (minutes)",
                placeholder = "e.g. 30",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            Spacer(Modifier.height(16.dp))

            UltinizerButton(
                text = "Create Task",
                onClick = viewModel::submit,
                loading = state.isLoading,
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}
