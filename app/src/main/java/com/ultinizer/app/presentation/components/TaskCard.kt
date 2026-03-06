package com.ultinizer.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultinizer.app.domain.model.*
import com.ultinizer.app.presentation.theme.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TaskCard(
    task: HouseholdTask,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDone = task.status == TaskStatus.DONE || task.status == TaskStatus.VERIFIED

    UltinizerCard(
        modifier = modifier.padding(bottom = 8.dp),
        onClick = onClick,
    ) {
        // Title row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Status indicator
            val statusColor = when (task.status) {
                TaskStatus.TODO -> Gray400
                TaskStatus.IN_PROGRESS -> Blue500
                TaskStatus.DONE -> Green500
                TaskStatus.VERIFIED -> Magenta500
            }
            Surface(
                modifier = Modifier.size(10.dp),
                shape = MaterialTheme.shapes.extraSmall,
                color = statusColor,
            ) {}

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = task.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                color = if (isDone) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Badges row
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            val priorityBadge = when (task.priority) {
                TaskPriority.LOW -> Pair("Low", BadgeColor.BLUE)
                TaskPriority.MEDIUM -> Pair("Medium", BadgeColor.YELLOW)
                TaskPriority.HIGH -> Pair("High", BadgeColor.ORANGE)
                TaskPriority.URGENT -> Pair("Urgent", BadgeColor.RED)
            }
            UltinizerBadge(label = priorityBadge.first, color = priorityBadge.second)

            task.category?.let {
                UltinizerBadge(label = it.name, color = BadgeColor.GRAY)
            }

            if (task.assignmentType == AssignmentType.SHARED) {
                UltinizerBadge(label = "Shared", color = BadgeColor.MAGENTA)
            }
        }

        // Bottom row: due date + subtask progress
        if (task.dueDate != null || task.subtasks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Due date
                task.dueDate?.let { dateStr ->
                    val dueDateColor = if (task.isOverdue) Red500 else Gray400
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = "Due date",
                        modifier = Modifier.size(14.dp),
                        tint = dueDateColor,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatDueDate(dateStr),
                        style = MaterialTheme.typography.bodySmall,
                        color = dueDateColor,
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Subtask progress
                if (task.subtasks.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Subtasks completed",
                        modifier = Modifier.size(14.dp),
                        tint = Gray400,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${task.completedSubtasks}/${task.totalSubtasks}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray400,
                    )
                }
            }
        }
    }
}

private fun formatDueDate(isoDate: String): String {
    return try {
        val instant = Instant.parse(isoDate)
        val localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate()
        val formatter = DateTimeFormatter.ofPattern("MMM d")
        localDate.format(formatter)
    } catch (_: Exception) {
        isoDate.take(10)
    }
}
