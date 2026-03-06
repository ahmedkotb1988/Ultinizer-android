package com.ultinizer.app.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ultinizer.app.presentation.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// --- Avatar Cache ---

object AvatarCache {
    private val _version = MutableStateFlow(0)
    val version = _version.asStateFlow()

    fun bump() {
        _version.value++
    }
}

// --- Avatar ---

enum class AvatarSize(val sizeDp: Dp, val fontSp: Int) {
    SM(32.dp, 12),
    MD(40.dp, 14),
    LG(56.dp, 18),
    XL(80.dp, 24),
}

@Composable
fun AvatarImage(
    uri: String?,
    name: String,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.MD,
) {
    val initials = name.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString("")
    val avatarVersion by AvatarCache.version.collectAsState()

    Box(
        modifier = modifier
            .size(size.sizeDp)
            .clip(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (uri != null) {
            val imageUrl = if (avatarVersion > 0) "$uri?v=$avatarVersion" else uri
            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    fontSize = size.fontSp.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

// --- Card ---

@Composable
fun UltinizerCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surface)
        .border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            shape = RoundedCornerShape(16.dp),
        )
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(16.dp)

    Column(modifier = cardModifier, content = content)
}

// --- Badge ---

enum class BadgeColor { MAGENTA, GREEN, BLUE, YELLOW, RED, GRAY, ORANGE }

@Composable
fun UltinizerBadge(
    label: String,
    color: BadgeColor = BadgeColor.MAGENTA,
    modifier: Modifier = Modifier,
) {
    val (bgColor, textColor) = when (color) {
        BadgeColor.MAGENTA -> Pair(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        BadgeColor.GREEN -> Pair(Green500.copy(alpha = 0.15f), Green500)
        BadgeColor.BLUE -> Pair(Blue500.copy(alpha = 0.15f), Blue500)
        BadgeColor.YELLOW -> Pair(Yellow500.copy(alpha = 0.15f), Yellow500)
        BadgeColor.RED -> Pair(Red500.copy(alpha = 0.15f), Red500)
        BadgeColor.GRAY -> Pair(Gray200, Gray600)
        BadgeColor.ORANGE -> Pair(Orange500.copy(alpha = 0.15f), Orange500)
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bgColor,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            ),
            color = textColor,
        )
    }
}

// --- FAB ---

@Composable
fun UltinizerFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.Add,
    contentDescription: String = "Create new task",
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .size(56.dp)
            .shadow(8.dp, CircleShape),
        containerColor = Magenta500,
        contentColor = Color.White,
        shape = CircleShape,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(28.dp),
        )
    }
}

// --- Skeleton / Shimmer ---

@Composable
fun LoadingShimmer(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmerAlpha",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .background(Gray200.copy(alpha = alpha)),
    )
}

@Composable
fun TaskCardSkeleton(modifier: Modifier = Modifier) {
    UltinizerCard(modifier = modifier.padding(bottom = 8.dp)) {
        LoadingShimmer(height = 16.dp)
        Spacer(modifier = Modifier.height(8.dp))
        LoadingShimmer(height = 12.dp, modifier = Modifier.fillMaxWidth(0.6f))
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LoadingShimmer(height = 20.dp, modifier = Modifier.width(60.dp))
            LoadingShimmer(height = 20.dp, modifier = Modifier.width(80.dp))
        }
    }
}

// --- Empty State ---

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Magenta50),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = Magenta500,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionTitle != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            UltinizerButton(
                text = actionTitle,
                onClick = onAction,
                modifier = Modifier.widthIn(max = 200.dp),
            )
        }
    }
}

// --- Error State ---

@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = Red500,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(16.dp))
            UltinizerButton(
                text = "Retry",
                onClick = onRetry,
                variant = ButtonVariant.OUTLINE,
                modifier = Modifier.widthIn(max = 200.dp),
            )
        }
    }
}

// --- Error Banner ---

@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Red500.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Red500.copy(alpha = 0.3f)),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = Red500,
        )
    }
}

// --- Success Banner ---

@Composable
fun SuccessBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Green500.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Green500.copy(alpha = 0.3f)),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = Green500,
            textAlign = TextAlign.Center,
        )
    }
}
