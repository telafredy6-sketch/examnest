package com.example.examnest.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF06110A),
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = EmeraldLight,
    onSecondary = Color(0xFF06110A),
    secondaryContainer = EmeraldDark,
    onSecondaryContainer = EmeraldLight,
    tertiary = GoldAccent,
    onTertiary = Color(0xFF1E1404),
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = GoldAccent,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF28322A),
    error = RedAccent,
    onError = Color.White,
    errorContainer = RedContainer,
    onErrorContainer = RedAccent
)

// Clean high contrast light scheme if requested
private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3F9E1),
    onPrimaryContainer = EmeraldDark,
    secondary = Color(0xFF12683A),
    onSecondary = Color.White,
    background = Color(0xFFF7FBF8),
    onBackground = Color(0xFF141D17),
    surface = Color.White,
    onSurface = Color(0xFF141D17),
    surfaceVariant = Color(0xFFE8EFEA),
    onSurfaceVariant = Color(0xFF435349),
    outline = Color(0xFFCBD6CF)
)

@Composable
fun ExamNestTheme(
    darkTheme: Boolean = true, // Default to ExamNest signature sleek dark theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
