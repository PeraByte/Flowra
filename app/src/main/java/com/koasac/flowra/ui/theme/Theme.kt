package com.koasac.flowra.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Extra design tokens we layer on top of Material3: gradient brushes,
 * elevated surface tints and a "muted" on-surface color. These are exposed
 * via a CompositionLocal so any screen can reach them.
 */
data class FlowraExtraColors(
    val backgroundBrush: Brush,
    val surfaceBrush: Brush,
    val brandBrush: Brush,
    val cardElevated: Color,
    val cardElevatedAlt: Color,
    val onSurfaceMuted: Color,
    val outlineSoft: Color,
    val accentMint: Color,
    val accentCoral: Color,
    val accentAmber: Color,
    val isDark: Boolean,
)

val LocalFlowraColors = staticCompositionLocalOf<FlowraExtraColors> {
    error("FlowraExtraColors not provided")
}

private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = LightSurfaceVar,
    onPrimaryContainer = Indigo,
    secondary = Violet,
    onSecondary = Color.White,
    tertiary = Mint,
    onTertiary = Color(0xFF003A33),
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVar,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    error = Coral,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    primaryContainer = DarkSurfaceVar,
    onPrimaryContainer = Color(0xFFD7CBFF),
    secondary = Indigo,
    onSecondary = Color.White,
    tertiary = Mint,
    onTertiary = Color(0xFF003A33),
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVar,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    error = Coral,
    onError = Color.White,
)

private fun lightExtras() = FlowraExtraColors(
    backgroundBrush = Brush.verticalGradient(
        colors = listOf(LightBgTint, LightBg, LightBg),
    ),
    surfaceBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFFBF9FF)),
    ),
    brandBrush = Brush.linearGradient(
        colors = listOf(Indigo, Violet),
    ),
    cardElevated = Color(0xFFFFFFFF),
    cardElevatedAlt = Color(0xFFFAF8FF),
    onSurfaceMuted = LightOnSurfaceMuted,
    outlineSoft = LightOutline,
    accentMint = Mint,
    accentCoral = Coral,
    accentAmber = Amber,
    isDark = false,
)

private fun darkExtras() = FlowraExtraColors(
    backgroundBrush = Brush.verticalGradient(
        colors = listOf(DarkBgTint, DarkBg, DarkBg),
    ),
    surfaceBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF1F1C39), Color(0xFF181530)),
    ),
    brandBrush = Brush.linearGradient(
        colors = listOf(Indigo, Violet),
    ),
    cardElevated = DarkSurface,
    cardElevatedAlt = DarkSurfaceVar,
    onSurfaceMuted = DarkOnSurfaceMuted,
    outlineSoft = DarkOutline,
    accentMint = Mint,
    accentCoral = Coral,
    accentAmber = Amber,
    isDark = true,
)

@Composable
fun FlowraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val extras = if (darkTheme) darkExtras() else lightExtras()

    // Edge-to-edge: transparent system bars + correct icon contrast.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalFlowraColors provides extras,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = FlowraTypography,
            content = content,
        )
    }
}

object FlowraTheme {
    val extras: FlowraExtraColors
        @Composable get() = LocalFlowraColors.current
}
