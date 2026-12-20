package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class SudarshanExtendedColors(
    val goldPrimary: Color,
    val goldBright: Color,
    val goldMuted: Color,
    val goldSubtle: Color,
    val goldBorder: Color,
    val profit: Color,
    val profitContainer: Color,
    val loss: Color,
    val lossContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val borderSubtle: Color,
    val textTertiary: Color
)

private val DefaultExtendedColors = SudarshanExtendedColors(
    goldPrimary = GoldPrimary,
    goldBright = GoldBright,
    goldMuted = GoldMuted,
    goldSubtle = GoldSubtle,
    goldBorder = GoldBorder,
    profit = ProfitEmerald,
    profitContainer = ProfitBg,
    loss = LossCrimson,
    lossContainer = LossBg,
    warning = WarningAmber,
    warningContainer = WarningBg,
    info = InfoSteel,
    infoContainer = InfoBg,
    borderSubtle = ObsidianBorder,
    textTertiary = TextTertiary
)

val LocalSudarshanColors = staticCompositionLocalOf { DefaultExtendedColors }

private val SudarshanDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = TextOnGold,
    primaryContainer = GoldSubtle,
    onPrimaryContainer = GoldBright,
    secondary = GoldBright,
    onSecondary = TextOnGold,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = ProfitEmerald,
    onTertiary = TextOnGold,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianBase,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianBase,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = ObsidianHigh,
    outline = ObsidianBorder,
    outlineVariant = GoldBorder,
    error = LossCrimson,
    onError = Color.White,
    errorContainer = LossBg,
    onErrorContainer = LossCrimson
)

val SudarshanShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object SudarshanTheme {
    val extended: SudarshanExtendedColors
        @Composable get() = LocalSudarshanColors.current
}

@Composable
fun TradeWithSudarshanTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    CompositionLocalProvider(LocalSudarshanColors provides DefaultExtendedColors) {
        MaterialTheme(
            colorScheme = SudarshanDarkColorScheme,
            typography = SudarshanTypography,
            shapes = SudarshanShapes,
            content = content
        )
    }
}
