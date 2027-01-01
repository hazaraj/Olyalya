package com.olyalya.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Weather condition color palettes
object WeatherColors {
    // Sunny - warm amber/orange gradients
    val Sunny = WeatherPalette(
        primary = Color(0xFFFFD54F),
        primaryVariant = Color(0xFFFFA726),
        secondary = Color(0xFFFFF3E0),
        surface = Color(0xFFFFFFFF),
        background = Color(0xFFFFF8E1),
        onPrimary = Color(0xFF3E2723),
        onSurface = Color(0xFF3E2723),
        gradientStart = Color(0xFFFFD54F),
        gradientEnd = Color(0xFFFFA726),
        gradientTop = Color(0xFFFFF3E0),
        gradientBottom = Color(0xFFFFE0B2)
    )
    
    // Cloudy - cool gray/blue gradients
    val Cloudy = WeatherPalette(
        primary = Color(0xFF90A4AE),
        primaryVariant = Color(0xFF546E7A),
        secondary = Color(0xFFECEFF1),
        surface = Color(0xFFFFFFFF),
        background = Color(0xFFF5F5F5),
        onPrimary = Color(0xFF263238),
        onSurface = Color(0xFF263238),
        gradientStart = Color(0xFF90A4AE),
        gradientEnd = Color(0xFF546E7A),
        gradientTop = Color(0xFFECEFF1),
        gradientBottom = Color(0xFFCFD8DC)
    )
    
    // Rainy - blue gradients
    val Rainy = WeatherPalette(
        primary = Color(0xFF64B5F6),
        primaryVariant = Color(0xFF1E88E5),
        secondary = Color(0xFFE3F2FD),
        surface = Color(0xFFFFFFFF),
        background = Color(0xFFE3F2FD),
        onPrimary = Color(0xFF0D47A1),
        onSurface = Color(0xFF0D47A1),
        gradientStart = Color(0xFF64B5F6),
        gradientEnd = Color(0xFF1E88E5),
        gradientTop = Color(0xFFE3F2FD),
        gradientBottom = Color(0xFFBBDEFB)
    )
    
    // Snowy - ice blue gradients
    val Snowy = WeatherPalette(
        primary = Color(0xFF81D4FA),
        primaryVariant = Color(0xFF0288D1),
        secondary = Color(0xFFE1F5FE),
        surface = Color(0xFFFFFFFF),
        background = Color(0xFFE1F5FE),
        onPrimary = Color(0xFF01579B),
        onSurface = Color(0xFF01579B),
        gradientStart = Color(0xFF81D4FA),
        gradientEnd = Color(0xFF0288D1),
        gradientTop = Color(0xFFE1F5FE),
        gradientBottom = Color(0xFFB3E5FC)
    )
    
    // Night - deep indigo
    val Night = WeatherPalette(
        primary = Color(0xFF3949AB),
        primaryVariant = Color(0xFF1A237E),
        secondary = Color(0xFFE8EAF6),
        surface = Color(0xFF1A1A2E),
        background = Color(0xFF0D0D1A),
        onPrimary = Color(0xFFFFFFFF),
        onSurface = Color(0xFFFFFFFF),
        gradientStart = Color(0xFF1A237E),
        gradientEnd = Color(0xFF0D47A1),
        gradientTop = Color(0xFF1A1A2E),
        gradientBottom = Color(0xFF0D0D1A)
    )
}

data class WeatherPalette(
    val primary: Color,
    val primaryVariant: Color,
    val secondary: Color,
    val surface: Color,
    val background: Color,
    val onPrimary: Color,
    val onSurface: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val gradientTop: Color,
    val gradientBottom: Color
)

@Composable
fun WeatherColorPalette(condition: com.olyalya.data.model.WeatherCondition, isNight: Boolean = false): WeatherPalette {
    return when {
        isNight -> WeatherColors.Night
        condition == com.olyalya.data.model.WeatherCondition.SUNNY -> WeatherColors.Sunny
        condition == com.olyalya.data.model.WeatherCondition.CLOUDY -> WeatherColors.Cloudy
        condition == com.olyalya.data.model.WeatherCondition.RAINY -> WeatherColors.Rainy
        condition == com.olyalya.data.model.WeatherCondition.SNOWY -> WeatherColors.Snowy
        else -> WeatherColors.Cloudy
    }
}