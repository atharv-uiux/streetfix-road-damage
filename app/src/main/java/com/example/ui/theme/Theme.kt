package com.example.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = DarkGreenPrimary,
    onPrimary = Color(0xFF003913),
    primaryContainer = DarkGreenContainer,
    onPrimaryContainer = Color(0xFFA6F5B4),
    secondary = StreetSecondaryContainer,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = Color(0xFFE1E5E1),
    onSurface = Color(0xFFE1E5E1),
    error = Color(0xFFFFB4AB)
)

private val LightColorScheme = lightColorScheme(
    primary = StreetGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = StreetGreenContainer,
    onPrimaryContainer = StreetOnGreenContainer,
    secondary = StreetSecondary,
    onSecondary = Color.White,
    secondaryContainer = StreetSecondaryContainer,
    tertiary = StreetWarning,
    background = StreetBackground,
    surface = StreetSurface,
    surfaceVariant = StreetSurfaceVariant,
    outline = StreetOutline,
    onBackground = StreetTextPrimary,
    onSurface = StreetTextPrimary,
    onSurfaceVariant = StreetTextSecondary,
    error = StreetHighSeverity,
    onError = Color.White
)

@Composable
fun StreetFixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve brand green by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
