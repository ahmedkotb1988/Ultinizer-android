package com.ultinizer.app.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val UltinizerShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),       // md in design spec
    medium = RoundedCornerShape(12.dp),      // lg in design spec
    large = RoundedCornerShape(16.dp),       // xl in design spec
    extraLarge = RoundedCornerShape(20.dp),  // 2xl in design spec
)
