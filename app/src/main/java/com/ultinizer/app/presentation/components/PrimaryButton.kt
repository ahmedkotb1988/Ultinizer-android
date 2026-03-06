package com.ultinizer.app.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultinizer.app.presentation.theme.*

enum class ButtonVariant { PRIMARY, SECONDARY, OUTLINE, GHOST, DANGER }
enum class ButtonSize { SM, MD, LG }

@Composable
fun UltinizerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.PRIMARY,
    size: ButtonSize = ButtonSize.MD,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
        label = "buttonScale",
    )

    val containerColor = when (variant) {
        ButtonVariant.PRIMARY -> Magenta500
        ButtonVariant.SECONDARY -> MaterialTheme.colorScheme.secondaryContainer
        ButtonVariant.OUTLINE -> Color.Transparent
        ButtonVariant.GHOST -> Color.Transparent
        ButtonVariant.DANGER -> Red500
    }

    val contentColor = when (variant) {
        ButtonVariant.PRIMARY -> Color.White
        ButtonVariant.SECONDARY -> MaterialTheme.colorScheme.onSecondaryContainer
        ButtonVariant.OUTLINE -> Magenta500
        ButtonVariant.GHOST -> MaterialTheme.colorScheme.onSurfaceVariant
        ButtonVariant.DANGER -> Color.White
    }

    val hPad = when (size) { ButtonSize.SM -> 12.dp; ButtonSize.MD -> 20.dp; ButtonSize.LG -> 24.dp }
    val vPad = when (size) { ButtonSize.SM -> 6.dp; ButtonSize.MD -> 12.dp; ButtonSize.LG -> 16.dp }
    val fontSize = when (size) { ButtonSize.SM -> 14.sp; ButtonSize.MD -> 16.sp; ButtonSize.LG -> 18.sp }

    val shape = when (size) {
        ButtonSize.SM -> MaterialTheme.shapes.small
        ButtonSize.MD -> MaterialTheme.shapes.medium
        ButtonSize.LG -> MaterialTheme.shapes.large
    }

    Button(
        onClick = {
            if (!loading) onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .scale(scale),
        enabled = enabled && !loading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = hPad, vertical = vPad),
        border = if (variant == ButtonVariant.OUTLINE) {
            ButtonDefaults.outlinedButtonBorder(enabled)
        } else null,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
