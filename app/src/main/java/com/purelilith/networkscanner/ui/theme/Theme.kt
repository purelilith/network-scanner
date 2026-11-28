package com.purelilith.networkscanner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp

@Immutable
data class AppColors(
    val accent: Color,
    val badgeBackground: Color,
    val badgeIcon: Color,
    val navInactive: Color,
    val scanCardTint: Color
)

private val LightAppColors = AppColors(
    accent = LightAccent,
    badgeBackground = LightBadgeBackground,
    badgeIcon = LightBadgeIcon,
    navInactive = LightMuted,
    scanCardTint = Color(0xFFE8EEF7)
)

private val DarkAppColors = AppColors(
    accent = DarkAccent,
    badgeBackground = DarkBadgeBackground,
    badgeIcon = DarkBadgeIcon,
    navInactive = DarkMuted,
    scanCardTint = Color(0xFF1B2A42)
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalAppColors = staticCompositionLocalOf { LightAppColors }

val MaterialTheme.appColors: AppColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColors.current

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE3FF),
    onPrimaryContainer = Color(0xFF14178F),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = LightLine,
    onSecondaryContainer = LightText,
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBackground,
    onBackground = LightText,
    surface = LightBackground,
    onSurface = LightText,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightMuted,
    outline = Color(0xFF94A3B8),
    outlineVariant = LightLine,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurface,
    surfaceContainer = Color(0xFFDAE2EC),
    surfaceContainerHigh = Color(0xFFD2DBE6),
    surfaceContainerHighest = LightLine
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = DarkMuted,
    onSecondary = DarkBackground,
    secondaryContainer = DarkLine,
    onSecondaryContainer = DarkText,
    tertiary = Color(0xFFFCD34D),
    onTertiary = Color(0xFF3B2F0B),
    tertiaryContainer = Color(0xFF3B2F0B),
    onTertiaryContainer = Color(0xFFFCD34D),
    error = Color(0xFFF87171),
    onError = Color(0xFF2B0A0A),
    errorContainer = Color(0xFF4C1D1D),
    onErrorContainer = Color(0xFFFECACA),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkBackground,
    onSurface = DarkText,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF64748B),
    outlineVariant = DarkLine,
    surfaceContainerLowest = Color(0xFF0B1220),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF243044),
    surfaceContainerHigh = Color(0xFF2B3A52),
    surfaceContainerHighest = DarkLine
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun appBackgroundBrush(): Brush = SolidColor(MaterialTheme.colorScheme.background)

@Composable
fun NetworkScannerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalAppColors provides if (darkTheme) DarkAppColors else LightAppColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}