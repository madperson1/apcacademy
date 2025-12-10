package com.apcacademy.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val APCShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

// Custom shapes for specific components
val ChapterCardShape = RoundedCornerShape(16.dp)
val SessionCardShape = RoundedCornerShape(24.dp)
val ButtonShape = RoundedCornerShape(14.dp)
val DialogShape = RoundedCornerShape(20.dp)
val IconContainerShape = RoundedCornerShape(12.dp)
