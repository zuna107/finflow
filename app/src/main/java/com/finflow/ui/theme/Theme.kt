package com.finflow.ui.theme

import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val FinFlowLightColorScheme = lightColorScheme(
    primary = ColorPrimary,
    onPrimary = Color.White,
    primaryContainer = ColorPrimaryLight,
    onPrimaryContainer = ColorPrimary,
    secondary = ColorIncome,
    onSecondary = Color.White,
    secondaryContainer = ColorIncomeBg,
    onSecondaryContainer = ColorIncome,
    tertiary = ColorExpense,
    onTertiary = Color.White,
    tertiaryContainer = ColorExpenseBg,
    onTertiaryContainer = ColorExpense,
    background = ColorBgApp,
    onBackground = ColorTextMain,
    surface = ColorSurface,
    onSurface = ColorTextMain,
    surfaceVariant = ColorSecondaryBg,
    onSurfaceVariant = ColorTextMuted,
    outline = ColorBorder
)

@OptIn(ExperimentalMaterial3Api::class)
private val FinFlowRippleConfiguration = RippleConfiguration(
    color = ColorTextMain,
    rippleAlpha = RippleAlpha(
        draggedAlpha = 0.06f,
        focusedAlpha = 0.05f,
        hoveredAlpha = 0.04f,
        pressedAlpha = 0.05f
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinFlowTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FinFlowLightColorScheme,
        typography = Typography
    ) {
        CompositionLocalProvider(LocalRippleConfiguration provides FinFlowRippleConfiguration) {
            content()
        }
    }
}
