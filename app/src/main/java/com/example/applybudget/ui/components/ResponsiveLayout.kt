package com.example.applybudget.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ScreenSizeClass {
    COMPACT,   // Narrow phones (< 360dp)
    STANDARD,  // Typical phones (360dp - 599dp)
    EXPANDED   // Large phones in landscape, foldables, tablets (>= 600dp)
}

@Composable
fun rememberScreenSizeClass(): ScreenSizeClass {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp < 360 -> ScreenSizeClass.COMPACT
        widthDp < 600 -> ScreenSizeClass.STANDARD
        else -> ScreenSizeClass.EXPANDED
    }
}

@Composable
fun responsiveHorizontalPadding(): Dp = when (rememberScreenSizeClass()) {
    ScreenSizeClass.COMPACT -> 12.dp
    ScreenSizeClass.STANDARD -> 16.dp
    ScreenSizeClass.EXPANDED -> 24.dp
}

/**
 * Centers content and caps line width on wide phones, foldables, and landscape
 * tablets so text and forms stay comfortable to scan across Android devices.
 */
@Composable
fun ResponsiveContentContainer(
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = 760.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxContentWidth)
        ) {
            content()
        }
    }
}
