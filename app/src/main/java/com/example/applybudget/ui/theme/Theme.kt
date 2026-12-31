package com.example.applybudget.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Calm, accessible civic / government service palette (WCAG AA+ contrast)
val BrandPrimary = Color(0xFF1B4965)            // Deep Civic Slate Navy
val BrandOnPrimary = Color(0xFFFFFFFF)
val BrandPrimaryContainer = Color(0xFFD9E8F2)   // Soft Mist Blue
val BrandSecondary = Color(0xFF2A6F72)          // Calm Civic Teal
val BrandSecondaryContainer = Color(0xFFDCEEEF) // Soft Seafoam Tint

val CivicBackground = Color(0xFFF5F7FA)         // Warm Off-White Mist
val CivicSurface = Color(0xFFFFFFFF)
val CivicSurfaceVariant = Color(0xFFEBF0F5)
val CivicOutline = Color(0xFFCBD5E1)
val CivicOnSurface = Color(0xFF102A43)          // Deep Charcoal Ink
val CivicOnSurfaceVariant = Color(0xFF486581)   // Muted Slate Ink

val WarningAmber = Color(0xFF9A4D00)
val WarningContainer = Color(0xFFFFF4E5)
val DangerRed = Color(0xFFA61B29)
val DangerContainer = Color(0xFFFDECEC)
val SuccessGreen = Color(0xFF1E6B3B)
val SuccessContainer = Color(0xFFE6F4EC)

private val LightColors = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandOnPrimary,
    primaryContainer = BrandPrimaryContainer,
    onPrimaryContainer = Color(0xFF0E2A3D),
    secondary = BrandSecondary,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = BrandSecondaryContainer,
    onSecondaryContainer = Color(0xFF133A3C),
    error = DangerRed,
    onError = Color(0xFFFFFFFF),
    errorContainer = DangerContainer,
    onErrorContainer = Color(0xFF6B0F1A),
    background = CivicBackground,
    onBackground = CivicOnSurface,
    surface = CivicSurface,
    onSurface = CivicOnSurface,
    surfaceVariant = CivicSurfaceVariant,
    onSurfaceVariant = CivicOnSurfaceVariant,
    outline = CivicOutline
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CC4E3),
    onPrimary = Color(0xFF0A2434),
    primaryContainer = Color(0xFF1B4965),
    onPrimaryContainer = Color(0xFFD9E8F2),
    secondary = Color(0xFF83C5C8),
    onSecondary = Color(0xFF0E3234),
    secondaryContainer = Color(0xFF1F4E51),
    onSecondaryContainer = Color(0xFFDCEEEF),
    error = Color(0xFFF2A6AD),
    onError = Color(0xFF4F0B13),
    errorContainer = Color(0xFF6E1A22),
    onErrorContainer = Color(0xFFFDECEC),
    background = Color(0xFF0F1B24),
    onBackground = Color(0xFFE4ECF2),
    surface = Color(0xFF16242F),
    onSurface = Color(0xFFE4ECF2),
    surfaceVariant = Color(0xFF223341),
    onSurfaceVariant = Color(0xFFA9BDCE),
    outline = Color(0xFF3E5568)
)

// Readable typography scale tuned for calm scanning and accessibility
val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp
    )
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun ApplyBudgetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
