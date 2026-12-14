package com.daliely.touristguide.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.daliely.touristguide.domain.model.ThemeMode

/**
 * Semantic colors used by every Daliely component. Screens must read these through
 * DalielyTheme.colors rather than hardcoding colors.
 */
data class DalielyColors(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val background: Color,
    val surface: Color,
    val surfaceWarm: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val success: Color,
    val error: Color,
    val onError: Color
)

val LightDalielyColors = DalielyColors(
    primary = DalielyNavy,
    onPrimary = DalielyWhite,
    secondary = DalielyTeal,
    onSecondary = DalielyWhite,
    accent = DalielyGold,
    onAccent = DalielyNavyDeep,
    background = DalielyCream,
    surface = DalielyWhite,
    surfaceWarm = DalielyWarmWhite,
    textPrimary = DalielyCharcoal,
    textSecondary = DalielyMutedGray,
    outline = DalielyOutline,
    primaryContainer = DalielyNavyContainer,
    onPrimaryContainer = DalielyNavyDeep,
    secondaryContainer = DalielyTealContainer,
    onSecondaryContainer = DalielyNavyDeep,
    accentContainer = DalielyGoldContainer,
    onAccentContainer = DalielyNavyDeep,
    success = DalielySuccess,
    error = DalielyError,
    onError = DalielyWhite
)

val DarkDalielyColors = DalielyColors(
    primary = DalielyDarkNavyAccent,
    onPrimary = DalielyDarkNavy,
    secondary = DalielyDarkTeal,
    onSecondary = DalielyDarkNavy,
    accent = DalielyDarkGold,
    onAccent = DalielyDarkNavy,
    background = DalielyDarkNavy,
    surface = DalielyDarkSurface,
    surfaceWarm = DalielyDarkSurfaceWarm,
    textPrimary = DalielyDarkCharcoal,
    textSecondary = DalielyDarkMutedGray,
    outline = DalielyDarkOutline,
    primaryContainer = DalielyDarkNavyContainer,
    onPrimaryContainer = DalielyDarkCharcoal,
    secondaryContainer = DalielyDarkTealContainer,
    onSecondaryContainer = DalielyDarkCharcoal,
    accentContainer = DalielyDarkGoldContainer,
    onAccentContainer = DalielyDarkCharcoal,
    success = Color(0xFF6FD3AC),
    error = DalielyDarkError,
    onError = DalielyDarkNavy
)

val LocalDalielyColors = staticCompositionLocalOf { LightDalielyColors }

/** Single access point for Daliely semantic colors. */
object DalielyTheme {
    val colors: DalielyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDalielyColors.current
}

/** Consistent corner language: calm, rounded, never bubbly. */
val DalielyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val LightColors = lightColorScheme(
    primary = DalielyNavy,
    onPrimary = DalielyWhite,
    primaryContainer = DalielyNavyContainer,
    onPrimaryContainer = DalielyNavyDeep,
    secondary = DalielyTeal,
    onSecondary = DalielyWhite,
    secondaryContainer = DalielyTealContainer,
    onSecondaryContainer = DalielyNavyDeep,
    tertiary = DalielyGold,
    onTertiary = DalielyNavyDeep,
    tertiaryContainer = DalielyGoldContainer,
    onTertiaryContainer = DalielyNavyDeep,
    background = DalielyCream,
    onBackground = DalielyCharcoal,
    surface = DalielyWhite,
    onSurface = DalielyCharcoal,
    surfaceVariant = DalielyWarmWhite,
    onSurfaceVariant = DalielyMutedGray,
    outline = DalielyOutline,
    outlineVariant = DalielyOutline,
    error = DalielyError,
    onError = DalielyWhite,
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = DalielyError
)

private val DarkColors = darkColorScheme(
    primary = DalielyDarkNavyAccent,
    onPrimary = DalielyDarkNavy,
    primaryContainer = DalielyDarkNavyContainer,
    onPrimaryContainer = DalielyDarkCharcoal,
    secondary = DalielyDarkTeal,
    onSecondary = DalielyDarkNavy,
    secondaryContainer = DalielyDarkTealContainer,
    onSecondaryContainer = DalielyDarkCharcoal,
    tertiary = DalielyDarkGold,
    onTertiary = DalielyDarkNavy,
    tertiaryContainer = DalielyDarkGoldContainer,
    onTertiaryContainer = DalielyDarkCharcoal,
    background = DalielyDarkNavy,
    onBackground = DalielyDarkCharcoal,
    surface = DalielyDarkSurface,
    onSurface = DalielyDarkCharcoal,
    surfaceVariant = DalielyDarkSurfaceWarm,
    onSurfaceVariant = DalielyDarkMutedGray,
    outline = DalielyDarkOutline,
    outlineVariant = DalielyDarkOutline,
    error = DalielyDarkError,
    onError = DalielyDarkNavy,
    errorContainer = Color(0xFF5C1F1A),
    onErrorContainer = DalielyDarkError
)

@Composable
fun DalielyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    // Brand colors are intentional; dynamic palettes are opt-in for users who want them.
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    val brandColors = if (darkTheme) DarkDalielyColors else LightDalielyColors

    androidx.compose.runtime.CompositionLocalProvider(
        LocalDalielyColors provides brandColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = DalielyShapes,
            content = content
        )
    }
}
