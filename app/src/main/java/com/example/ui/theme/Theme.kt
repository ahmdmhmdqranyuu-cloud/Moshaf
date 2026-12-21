package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class TajweedSemanticColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val errorStrong: Color,
    val errorContainerSoft: Color,
    val goldAccent: Color,
    val goldContainer: Color
)

private val LightTajweedColors = TajweedSemanticColors(
    success = SuccessJade,
    successContainer = SuccessContainerLight,
    warning = WarningAmber,
    warningContainer = WarningContainerLight,
    errorStrong = ErrorCrimson,
    errorContainerSoft = ErrorContainerLight,
    goldAccent = GoldAntique,
    goldContainer = GoldContainerLight
)

private val DarkTajweedColors = TajweedSemanticColors(
    success = SuccessJadeDark,
    successContainer = SuccessContainerDark,
    warning = WarningAmberDark,
    warningContainer = WarningContainerDark,
    errorStrong = ErrorCrimsonDark,
    errorContainerSoft = ErrorContainerDark,
    goldAccent = DarkGoldSecondary,
    goldContainer = DarkGoldContainer
)

val LocalTajweedColors = staticCompositionLocalOf { LightTajweedColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = ParchmentSurface,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = GoldAntique,
    onSecondary = ParchmentSurface,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = EmeraldSoft,
    onTertiary = ParchmentSurface,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineSand,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = OnDarkEmerald,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = OnDarkEmeraldContainer,
    secondary = DarkGoldSecondary,
    onSecondary = OnDarkGold,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = OnDarkGoldContainer,
    tertiary = DarkEmeraldPrimary,
    onTertiary = OnDarkEmerald,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    error = ErrorCrimsonDark,
    onError = Color(0xFF3E0B07),
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorCrimsonDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartSheikhTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val tajweedColors = if (darkTheme) DarkTajweedColors else LightTajweedColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalTajweedColors provides tajweedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
