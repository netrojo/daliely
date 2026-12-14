package com.daliely.touristguide.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.daliely.touristguide.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = Teal700,
    onPrimary = Color.White,
    primaryContainer = Teal100,
    onPrimaryContainer = Color(0xFF00332F),
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBD2),
    onSecondaryContainer = Color(0xFF3B0A00),
    tertiary = Gold,
    onTertiary = Color(0xFF3A2500),
    background = OffWhite,
    onBackground = Color(0xFF1C1B18),
    surface = OffWhite,
    onSurface = Color(0xFF1C1B18),
    surfaceVariant = Color(0xFFEAE6DD),
    onSurfaceVariant = Color(0xFF4A4741),
    outline = Color(0xFF7A7670),
    error = ErrorRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Teal500,
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF00504A),
    onPrimaryContainer = Teal100,
    secondary = Color(0xFFFFB59D),
    onSecondary = Color(0xFF5D190A),
    secondaryContainer = Color(0xFF7B2E1D),
    onSecondaryContainer = Color(0xFFFFDBD2),
    tertiary = Gold,
    onTertiary = Color(0xFF3E2D00),
    background = Color(0xFF141311),
    onBackground = Color(0xFFE6E2D9),
    surface = Color(0xFF141311),
    onSurface = Color(0xFFE6E2D9),
    surfaceVariant = Color(0xFF4A4741),
    onSurfaceVariant = Color(0xFFCBC6BD),
    outline = Color(0xFF949088),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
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
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
