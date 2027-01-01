package com.olyalya.presentation.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E88E5),
    primaryContainer = Color(0xFFE3F2FD),
    secondary = Color(0xFF0288D1),
    secondaryContainer = Color(0xFFE1F5FE),
    tertiary = Color(0xFF3949AB),
    tertiaryContainer = Color(0xFFE8EAF6),
    surface = Color(0xFFFFFFFF),
    background = Color(0xFFFAFAFA),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF0D47A1),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF01579B),
    onTertiary = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1A2E),
    outline = Color(0xFF90A4AE)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF64B5F6),
    primaryContainer = Color(0xFF1565C0),
    secondary = Color(0xFF81D4FA),
    secondaryContainer = Color(0xFF0277BD),
    tertiary = Color(0xFF7986CB),
    tertiaryContainer = Color(0xFF283593),
    surface = Color(0xFF1E1E2E),
    background = Color(0xFF12121A),
    onPrimary = Color(0xFF0D47A1),
    onPrimaryContainer = Color(0xFFE3F2FD),
    onSecondary = Color(0xFF01579B),
    onSecondaryContainer = Color(0xFFE1F5FE),
    onTertiary = Color(0xFFE8EAF6),
    onSurface = Color(0xFFFFFFFF),
    outline = Color(0xFF546E7A)
)

@Composable
fun OlyalyaTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = WeatherTypographySet,
        shapes = WeatherShapes,
        content = content
    )
}

@Composable
fun OlyalyaTheme(
    context: Context,
    content: @Composable () -> Unit
) {
    val uiMode = androidx.compose.ui.platform.LocalConfiguration.current.uiMode
    val darkTheme = (uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
        android.content.res.Configuration.UI_MODE_NIGHT_YES
    
    OlyalyaTheme(darkTheme = darkTheme, content = content)
}