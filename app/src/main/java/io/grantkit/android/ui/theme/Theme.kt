package io.grantkit.android.ui.theme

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

// Primary colors (blue)
val Primary50 = Color(0xFFEFF6FF)
val Primary100 = Color(0xFFDBEAFE)
val Primary200 = Color(0xFFBFDBFE)
val Primary300 = Color(0xFF93C5FD)
val Primary400 = Color(0xFF60A5FA)
val Primary500 = Color(0xFF3B82F6)
val Primary600 = Color(0xFF2563EB)
val Primary700 = Color(0xFF1D4ED8)
val Primary800 = Color(0xFF1E40AF)
val Primary900 = Color(0xFF1E3A8A)

// Secondary colors (slate)
val Secondary50 = Color(0xFFF8FAFC)
val Secondary100 = Color(0xFFF1F5F9)
val Secondary200 = Color(0xFFE2E8F0)
val Secondary300 = Color(0xFFCBD5E1)
val Secondary400 = Color(0xFF94A3B8)
val Secondary500 = Color(0xFF64748B)
val Secondary600 = Color(0xFF475569)
val Secondary700 = Color(0xFF334155)
val Secondary800 = Color(0xFF1E293B)
val Secondary900 = Color(0xFF0F172A)

// Status colors
val Success = Color(0xFF22C55E)
val Warning = Color(0xFFF59E0B)
val Error = Color(0xFFEF4444)

private val LightColorScheme = lightColorScheme(
    primary = Primary600,
    onPrimary = Color.White,
    primaryContainer = Primary100,
    onPrimaryContainer = Primary900,
    secondary = Secondary600,
    onSecondary = Color.White,
    secondaryContainer = Secondary100,
    onSecondaryContainer = Secondary900,
    tertiary = Primary400,
    background = Secondary50,
    onBackground = Secondary900,
    surface = Color.White,
    onSurface = Secondary900,
    surfaceVariant = Secondary100,
    onSurfaceVariant = Secondary600,
    outline = Secondary300,
    outlineVariant = Secondary200,
    error = Error,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Primary400,
    onPrimary = Primary900,
    primaryContainer = Primary800,
    onPrimaryContainer = Primary100,
    secondary = Secondary400,
    onSecondary = Secondary900,
    secondaryContainer = Secondary800,
    onSecondaryContainer = Secondary100,
    tertiary = Primary300,
    background = Secondary900,
    onBackground = Secondary100,
    surface = Secondary800,
    onSurface = Secondary100,
    surfaceVariant = Secondary700,
    onSurfaceVariant = Secondary300,
    outline = Secondary600,
    outlineVariant = Secondary700,
    error = Color(0xFFF87171),
    onError = Color.Black
)

@Composable
fun GrantKitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
