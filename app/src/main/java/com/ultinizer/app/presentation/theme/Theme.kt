package com.ultinizer.app.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Magenta500,
    onPrimary = Color.White,
    primaryContainer = Magenta100,
    onPrimaryContainer = Magenta700,
    secondary = Gray600,
    onSecondary = Color.White,
    secondaryContainer = Gray100,
    onSecondaryContainer = Gray900,
    tertiary = Blue500,
    onTertiary = Color.White,
    background = Color.White,
    onBackground = Gray900,
    surface = Color.White,
    onSurface = Gray900,
    surfaceVariant = Gray50,
    onSurfaceVariant = Gray600,
    outline = Gray200,
    outlineVariant = Gray100,
    error = Red500,
    onError = Color.White,
    errorContainer = Red50,
    onErrorContainer = Red600,
    inverseSurface = Gray900,
    inverseOnSurface = Color.White,
    surfaceContainerHighest = Gray100,
    surfaceContainerHigh = Gray50,
    surfaceContainer = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainerLowest = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = Magenta400,
    onPrimary = Color.White,
    primaryContainer = Magenta900,
    onPrimaryContainer = Magenta300,
    secondary = Gray400,
    onSecondary = Gray900,
    secondaryContainer = Gray800,
    onSecondaryContainer = Gray100,
    tertiary = Blue500,
    onTertiary = Color.White,
    background = Gray950,
    onBackground = Gray50,
    surface = Gray900,
    onSurface = Gray50,
    surfaceVariant = Gray800,
    onSurfaceVariant = Gray400,
    outline = Gray700,
    outlineVariant = Gray800,
    error = Red500,
    onError = Color.White,
    errorContainer = Red900,
    onErrorContainer = Red400,
    inverseSurface = Gray50,
    inverseOnSurface = Gray900,
    surfaceContainerHighest = Gray800,
    surfaceContainerHigh = Gray800,
    surfaceContainer = Gray900,
    surfaceContainerLow = Gray900,
    surfaceContainerLowest = Gray950,
)

@Composable
fun UltinizerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UltinizerTypography,
            shapes = UltinizerShapes,
            content = content,
        )
    }
}
