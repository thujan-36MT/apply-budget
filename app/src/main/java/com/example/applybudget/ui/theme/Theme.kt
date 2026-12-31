package com.example.applybudget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandPrimary = Color(0xFF1B5E20)
val BrandOnPrimary = Color(0xFFFFFFFF)
val BrandPrimaryContainer = Color(0xFFC8E6C9)
val BrandSecondary = Color(0xFF00695C)
val WarningAmber = Color(0xFFEF6C00)
val WarningContainer = Color(0xFFFFF3E0)
val DangerRed = Color(0xFFC62828)
val DangerContainer = Color(0xFFFFEBEE)
val SuccessGreen = Color(0xFF2E7D32)
val SuccessContainer = Color(0xFFE8F5E9)

private val LightColors = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandOnPrimary,
    primaryContainer = BrandPrimaryContainer,
    secondary = BrandSecondary,
    error = DangerRed,
    errorContainer = DangerContainer,
    background = Color(0xFFF6F8F6),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEDF2EE)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0A2E0D),
    primaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFF4DB6AC),
    error = Color(0xFFEF9A9A),
    errorContainer = Color(0xFF5F1515)
)

@Composable
fun ApplyBudgetTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
