package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.domain.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = BrandVioletBright,
    onPrimary = BrandObsidian,
    primaryContainer = BrandVioletContainerDark,
    onPrimaryContainer = BrandVioletBright,
    secondary = BrandTurquoiseBright,
    onSecondary = BrandObsidian,
    secondaryContainer = BrandTurquoiseContainerDark,
    onSecondaryContainer = BrandTurquoiseBright,
    tertiary = BrandTurquoiseBright,
    onTertiary = BrandObsidian,
    background = BrandObsidian,
    onBackground = BrandPureWhite,
    surface = BrandCharcoal,
    onSurface = BrandPureWhite,
    surfaceVariant = BrandCharcoalElevated,
    onSurfaceVariant = BrandMutedDark,
    outline = BrandBorderDark,
    outlineVariant = BrandBorderDark,
    error = SemanticErrorDark,
    onError = BrandObsidian,
    errorContainer = SemanticErrorContainerDark,
    onErrorContainer = SemanticErrorDark
)

private val LightColorScheme = lightColorScheme(
    primary = BrandViolet,
    onPrimary = BrandPureWhite,
    primaryContainer = BrandVioletContainerLight,
    onPrimaryContainer = BrandVioletDeep,
    secondary = BrandTurquoise,
    onSecondary = BrandPureWhite,
    secondaryContainer = BrandTurquoiseContainerLight,
    onSecondaryContainer = BrandTurquoise,
    tertiary = BrandTurquoise,
    onTertiary = BrandPureWhite,
    background = BrandSnow,
    onBackground = BrandInk,
    surface = BrandPureWhite,
    onSurface = BrandInk,
    surfaceVariant = BrandCloud,
    onSurfaceVariant = BrandMutedLight,
    outline = BrandBorderLight,
    outlineVariant = BrandBorderLight,
    error = SemanticErrorLight,
    onError = BrandPureWhite,
    errorContainer = SemanticErrorContainerLight,
    onErrorContainer = SemanticErrorLight
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CostosProTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
