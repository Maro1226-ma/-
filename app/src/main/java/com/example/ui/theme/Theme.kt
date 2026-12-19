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
data class NoorExtendedColors(
    val gold: Color,
    val goldShimmer: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val sanctuaryDark: Color,
    val activePrayerBg: Color,
    val completedTint: Color,
    val subtleDivider: Color
)

val LocalNoorColors = staticCompositionLocalOf {
    NoorExtendedColors(
        gold = GoldAntique,
        goldShimmer = GoldShimmer,
        goldContainer = GoldSoftLight,
        onGoldContainer = Color(0xFF4A3509),
        sanctuaryDark = EmeraldDeep,
        activePrayerBg = SageContainerLight,
        completedTint = EmeraldPrimary,
        subtleDivider = OutlineParchment
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = SageContainerLight,
    onPrimaryContainer = Color(0xFF063326),
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldSoftLight,
    onSecondaryContainer = Color(0xFF4A3509),
    tertiary = TealCelestial,
    onTertiary = Color.White,
    tertiaryContainer = TealMistLight,
    onTertiaryContainer = Color(0xFF0D2E3C),
    background = IvoryBackground,
    onBackground = InkDark,
    surface = CreamSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = CreamSurface,
    surfaceContainerLow = Color(0xFFF6F2E9),
    surfaceContainer = ParchmentContainer,
    surfaceContainerHigh = ParchmentContainerHigh,
    surfaceContainerHighest = Color(0xFFDFD7C6),
    outline = OutlineParchment,
    outlineVariant = Color(0xFFE6DFD1),
    error = ErrorCrimsonLight,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldSoft,
    onPrimary = Color(0xFF04261C),
    primaryContainer = SageContainerDark,
    onPrimaryContainer = Color(0xFFC0E8D7),
    secondary = GoldShimmer,
    onSecondary = Color(0xFF332404),
    secondaryContainer = GoldSoftDark,
    onSecondaryContainer = Color(0xFFF3DCA4),
    tertiary = Color(0xFF7CB7CE),
    onTertiary = Color(0xFF082735),
    tertiaryContainer = TealMistDark,
    onTertiaryContainer = Color(0xFFCCE7F2),
    background = MidnightBackground,
    onBackground = IvoryText,
    surface = PineSurface,
    onSurface = IvoryText,
    surfaceVariant = PineContainer,
    onSurfaceVariant = SageMutedText,
    surfaceContainerLowest = Color(0xFF08120F),
    surfaceContainerLow = PineSurface,
    surfaceContainer = PineContainer,
    surfaceContainerHigh = PineContainerHigh,
    surfaceContainerHighest = Color(0xFF28473D),
    outline = OutlinePine,
    outlineVariant = Color(0xFF1F362E),
    error = ErrorCrimsonDark,
    onError = Color(0xFF690005)
)

private val LightNoorColors = NoorExtendedColors(
    gold = GoldAntique,
    goldShimmer = GoldShimmer,
    goldContainer = GoldSoftLight,
    onGoldContainer = Color(0xFF4A3509),
    sanctuaryDark = EmeraldDeep,
    activePrayerBg = SageContainerLight,
    completedTint = EmeraldPrimary,
    subtleDivider = Color(0xFFE5DECF)
)

private val DarkNoorColors = NoorExtendedColors(
    gold = GoldShimmer,
    goldShimmer = Color(0xFFF0C973),
    goldContainer = GoldSoftDark,
    onGoldContainer = Color(0xFFF3DCA4),
    sanctuaryDark = Color(0xFF0D2B23),
    activePrayerBg = SageContainerDark,
    completedTint = EmeraldSoft,
    subtleDivider = Color(0xFF213A32)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

@Composable
fun NoorTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val noorColors = if (isDark) DarkNoorColors else LightNoorColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalNoorColors provides noorColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
