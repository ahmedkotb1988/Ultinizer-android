package com.ultinizer.app.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Spacing(
    val tiny: Dp = 2.dp,          // 0.5
    val minimal: Dp = 4.dp,       // 1
    val labelBottom: Dp = 6.dp,   // 1.5
    val small: Dp = 8.dp,         // 2
    val mediumSmall: Dp = 10.dp,  // 2.5
    val medium: Dp = 12.dp,       // 3
    val standard: Dp = 16.dp,     // 4
    val screen: Dp = 20.dp,       // 5
    val section: Dp = 24.dp,      // 6
    val large: Dp = 32.dp,        // 8
    val screenBottom: Dp = 40.dp, // 10
    val fabBottom: Dp = 96.dp,    // 24
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }
