package com.apcacademy.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Brand Colors (from website CSS --primary, --secondary)
val Primary = Color(0xFF1A237E)
val PrimaryDark = Color(0xFF283593)
val Secondary = Color(0xFFFFD700)  // Gold

// Background Colors
val Light = Color(0xFFF8F9FA)
val Dark = Color(0xFF121212)
val Surface = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF1E1E1E)

// Text Colors
val TextLight = Color(0xFFF5F5F5)
val TextDark = Color(0xFF212529)
val TextSecondary = Color(0xFF6C757D)

// Status Colors
val Danger = Color(0xFFD93025)
val Success = Color(0xFF2E7D32)
val Info = Color(0xFF1976D2)
val Warning = Color(0xFFFF9800)

// Session Card Gradient Colors (from ShopPage.tsx cardThemes)
val GradientPurple = listOf(Color(0xFF667EEA), Color(0xFF764BA2))
val GradientPink = listOf(Color(0xFFF093FB), Color(0xFFF5576C))
val GradientBlue = listOf(Color(0xFF4FACFE), Color(0xFF00F2FE))
val GradientGreen = listOf(Color(0xFF43E97B), Color(0xFF38F9D7))
val GradientOrange = listOf(Color(0xFFFA709A), Color(0xFFFEE140))
val GradientTeal = listOf(Color(0xFFA8EDEA), Color(0xFFFED6E3))

// All gradient themes for cycling
val SessionGradients = listOf(
    GradientPurple,
    GradientPink,
    GradientBlue,
    GradientGreen,
    GradientOrange,
    GradientTeal
)

// Chapter Card Colors
val ChapterColors = listOf(
    Color(0xFFE91E63),  // Chapter 1
    Color(0xFF9C27B0),  // Chapter 2
    Color(0xFF673AB7),  // Chapter 3
    Color(0xFF3F51B5),  // Chapter 4
    Color(0xFF2196F3),  // Chapter 5
    Color(0xFF00BCD4),  // Chapter 6
    Color(0xFF009688),  // Chapter 7
    Color(0xFF4CAF50),  // Chapter 8
    Color(0xFF8BC34A),  // Chapter 9
    Color(0xFFFF9800),  // Chapter 10
    Color(0xFFFF5722),  // Chapter 11
    Color(0xFF795548),  // Chapter 12
    Color(0xFF607D8B),  // Chapter 13
    Color(0xFF9E9E9E)   // Chapter 14
)

fun getChapterColor(chapterId: Int): Color {
    return ChapterColors.getOrElse(chapterId - 1) { Primary }
}

fun getSessionGradient(index: Int): List<Color> {
    return SessionGradients[index % SessionGradients.size]
}
