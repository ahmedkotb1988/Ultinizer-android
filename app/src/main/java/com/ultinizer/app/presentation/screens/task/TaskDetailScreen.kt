package com.ultinizer.app.presentation.screens.task

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultinizer.app.domain.model.TaskPriority
import com.ultinizer.app.domain.model.TaskStatus
import com.ultinizer.app.presentation.components.*
import com.ultinizer.app.presentation.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TaskDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    viewModel: TaskDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportCommentId by remember { mutableStateOf("") }
    var selectedReportReason by remember { mutableStateOf<String?>(null) }
    var reportDescription by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                TaskDetailEvent.NavigateBack -> onNavigateBack()
                is TaskDetailEvent.ShowToast -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Task") },
            text = { Text("Are you sure you want to delete this task?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteTask()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Red500),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    // Report dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = {
                showReportDialog = false
                selectedReportReason = null
                reportDescription = ""
            },
            title = { Text("Report Comment") },
            text = {
                Column {
                    Text(
                        "Why are you reporting this comment?",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(12.dp))

                    val reasons = listOf(
                        "spam" to "Spam",
                        "harassment" to "Harassment",
                        "inappropriate" to "Inappropriate Content",
                        "other" to "Other",
                    )
                    reasons.forEach { (value, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReportReason = value }
                                .padding(vertical = 6.dp),
                        ) {
                            RadioButton(
                                selected = selectedReportReason == value,
                                onClick = { selectedReportReason = value },
                                colors = RadioButtonDefaults.colors(selectedColor = Magenta500),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    if (selectedReportReason == "other") {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = reportDescription,
                            onValueChange = { reportDescription = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Describe the issue...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = MaterialTheme.shapes.medium,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedReportReason?.let { reason ->
                            viewModel.reportComment(
                                commentId = reportCommentId,
                                reason = reason,
                                description = if (reason == "other") reportDescription.takeIf { it.isNotBlank() } else null,
                            )
                        }
                        showReportDialog = false
                        selectedReportReason = null
                        reportDescription = ""
                    },
                    enabled = selectedReportReason != null,
                ) {
                    Text("Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showReportDialog = false
                    selectedReportReason = null
                    reportDescription = ""
                }) {
                    Text("Cancel")
                }
            },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back", tint = Magenta500)
                    Spacer(Modifier.width(4.dp))
                    Text("Back", color = Magenta500)
                }
                Row {
                    state.task?.let { task ->
                        IconButton(onClick = { onNavigateToEdit(task.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit task", tint = Gray400)
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete task", tint = Red500)
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Comment input
            state.task?.let {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 2.dp,
                    shadowElevation = 4.dp,
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        state.replyTo?.let { reply ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Replying to ${reply.author?.displayName ?: ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Magenta500,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { viewModel.setReplyTo(null) },
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Cancel reply", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = commentText,
                                onValueChange = { commentText = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Add a comment...") },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = false,
                                maxLines = 3,
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (commentText.isNotBlank()) {
                                        viewModel.submitComment(commentText)
                                        commentText = ""
                                    }
                                },
                                enabled = commentText.isNotBlank() && !state.isSubmittingComment,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Magenta500, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (state.isSubmittingComment) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = androidx.compose.ui.graphics.Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Icon(
                                            Icons.Filled.Send,
                                            contentDescription = "Send comment",
                                            tint = androidx.compose.ui.graphics.Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        if (state.isLoading || state.task == null) {
            Column(modifier = Modifier.padding(padding).padding(20.dp)) {
                TaskCardSkeleton()
                TaskCardSkeleton()
            }
            return@Scaffold
        }

        val task = state.task!!

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            // Title
            Text(
                text = task.title,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Badges
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val (pLabel, pColor) = when (task.priority) {
                    TaskPriority.LOW -> "Low" to BadgeColor.BLUE
                    TaskPriority.MEDIUM -> "Medium" to BadgeColor.YELLOW
                    TaskPriority.HIGH -> "High" to BadgeColor.ORANGE
                    TaskPriority.URGENT -> "Urgent" to BadgeColor.RED
                }
                UltinizerBadge(label = pLabel, color = pColor)
                task.category?.let { UltinizerBadge(label = it.name, color = BadgeColor.GRAY) }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status selector
            UltinizerCard {
                Text(
                    "Status",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val statuses = listOf(
                        Triple(TaskStatus.TODO, "To Do", Icons.Outlined.RadioButtonUnchecked),
                        Triple(TaskStatus.IN_PROGRESS, "In Progress", Icons.Outlined.AccessTime),
                        Triple(TaskStatus.DONE, "Done", Icons.Filled.CheckCircle),
                        Triple(TaskStatus.VERIFIED, "Verified", Icons.Filled.VerifiedUser),
                    )
                    statuses.forEach { (status, label, icon) ->
                        val selected = task.status == status
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) Magenta500 else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .background(
                                    if (selected) Magenta500.copy(alpha = 0.08f) else androidx.compose.ui.graphics.Color.Transparent,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { viewModel.onStatusChange(status) }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                icon,
                                contentDescription = if (selected) "Status: $label (selected)" else "Set status to $label",
                                modifier = Modifier.size(18.dp),
                                tint = if (selected) Magenta500 else Gray400,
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
            }

            // Description
            if (!task.description.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                UltinizerCard {
                    Text(
                        "Description",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(task.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Due date
            if (task.dueDate != null) {
                Spacer(Modifier.height(12.dp))
                UltinizerCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.CalendarToday,
                            contentDescription = if (task.isOverdue) "Overdue" else "Due date",
                            modifier = Modifier.size(20.dp),
                            tint = if (task.isOverdue) Red500 else Magenta500,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Due Date", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                formatFullDate(task.dueDate),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (task.isOverdue) Red500 else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Assignees
            if (task.assignees.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                UltinizerCard {
                    Text(
                        "Assigned To",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(8.dp))
                    task.assignees.forEach { assignee ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp),
                        ) {
                            AvatarImage(uri = assignee.user?.avatarUrl, name = assignee.user?.displayName ?: "?", size = AvatarSize.SM)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                assignee.user?.displayName ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            assignee.user?.roleLabel?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.width(4.dp))
                                Text("($it)", style = MaterialTheme.typography.bodySmall, color = Gray400)
                            }
                        }
                    }
                }
            }

            // Subtasks
            if (task.subtasks.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                UltinizerCard {
                    Text(
                        "Subtasks (${task.completedSubtasks}/${task.totalSubtasks})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(8.dp))
                    task.subtasks.sortedBy { it.sortOrder }.forEach { subtask ->
                        val toggling = subtask.id in state.togglingSubtasks
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (toggling) 0.5f else 1f)
                                .clickable(enabled = !toggling) {
                                    viewModel.toggleSubtask(subtask.id, subtask.isCompleted)
                                }
                                .padding(vertical = 4.dp),
                        ) {
                            Icon(
                                if (subtask.isCompleted) Icons.Filled.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                                contentDescription = if (subtask.isCompleted) "Completed: ${subtask.title}" else "Incomplete: ${subtask.title}",
                                modifier = Modifier.size(20.dp),
                                tint = if (subtask.isCompleted) Green500 else Gray400,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                subtask.title,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (subtask.isCompleted) Gray400 else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Comments
            Spacer(Modifier.height(16.dp))
            Text(
                "Comments (${state.comments.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))

            val rootComments = state.comments.filter { it.parentId == null }
            val childComments = state.comments.filter { it.parentId != null }
            val currentUserId = state.currentUserId

            rootComments.forEach { comment ->
                CommentItemView(
                    comment = comment,
                    isOwnComment = comment.authorId == currentUserId,
                    onReply = { viewModel.setReplyTo(comment) },
                    onDelete = { viewModel.deleteComment(comment.id) },
                    onReport = {
                        reportCommentId = comment.id
                        showReportDialog = true
                    },
                )
                childComments.filter { it.parentId == comment.id }.forEach { reply ->
                    CommentItemView(
                        comment = reply,
                        isOwnComment = reply.authorId == currentUserId,
                        onReply = { viewModel.setReplyTo(reply) },
                        onDelete = { viewModel.deleteComment(reply.id) },
                        onReport = {
                            reportCommentId = reply.id
                            showReportDialog = true
                        },
                        indent = 24.dp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun CommentItemView(
    comment: com.ultinizer.app.domain.model.Comment,
    isOwnComment: Boolean,
    onReply: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    indent: androidx.compose.ui.unit.Dp = 0.dp,
) {
    Column(
        modifier = Modifier
            .padding(start = indent, bottom = 12.dp)
            .fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarImage(
                uri = comment.author?.avatarUrl,
                name = comment.author?.displayName ?: "?",
                size = AvatarSize.SM,
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    comment.author?.displayName ?: "",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    formatRelativeTime(comment.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            comment.content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row {
            TextButton(onClick = onReply, contentPadding = PaddingValues(0.dp)) {
                Text("Reply", style = MaterialTheme.typography.bodySmall, color = Gray400)
            }
            if (isOwnComment) {
                TextButton(onClick = onDelete, contentPadding = PaddingValues(0.dp)) {
                    Text("Delete", style = MaterialTheme.typography.bodySmall, color = Gray400)
                }
            } else {
                TextButton(onClick = onReport, contentPadding = PaddingValues(0.dp)) {
                    Icon(
                        Icons.Outlined.Flag,
                        contentDescription = "Report comment",
                        modifier = Modifier.size(14.dp),
                        tint = Gray400,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Report", style = MaterialTheme.typography.bodySmall, color = Gray400)
                }
            }
        }
    }
}

private fun formatFullDate(isoDate: String): String {
    return try {
        val instant = Instant.parse(isoDate)
        val zdt = instant.atZone(ZoneId.systemDefault())
        val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a", Locale.US)
        zdt.format(formatter)
    } catch (_: Exception) {
        isoDate
    }
}

private fun formatRelativeTime(isoDate: String): String {
    return try {
        val instant = Instant.parse(isoDate)
        val minutes = java.time.Duration.between(instant, Instant.now()).toMinutes()
        when {
            minutes < 1 -> "just now"
            minutes < 60 -> "${minutes}m ago"
            minutes < 1440 -> "${minutes / 60}h ago"
            else -> "${minutes / 1440}d ago"
        }
    } catch (_: Exception) {
        isoDate
    }
}
