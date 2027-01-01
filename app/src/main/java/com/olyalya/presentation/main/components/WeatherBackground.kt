package com.olyalya.presentation.main.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.olyalya.data.model.WeatherCondition
import com.olyalya.presentation.theme.WeatherColorPalette

@Composable
fun WeatherBackground(
    condition: WeatherCondition,
    isNight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = WeatherColorPalette(condition, isNight)
    
    val animatedStart by animateColorAsState(
        targetValue = palette.gradientStart,
        animationSpec = tween(2000)
    )
    val animatedEnd by animateColorAsState(
        targetValue = palette.gradientEnd,
        animationSpec = tween(2000)
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.gradientTop.copy(alpha = 0.9f),
                        animatedStart.copy(alpha = 0.7f),
                        animatedEnd.copy(alpha = 0.5f),
                        palette.gradientBottom.copy(alpha = 0.3f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle weather-specific decorative elements could go here
    }
}

@Composable
fun WeatherBackgroundSimple(
    condition: WeatherCondition,
    isNight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = WeatherColorPalette(condition, isNight)
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.gradientTop,
                        palette.gradientStart,
                        palette.gradientEnd,
                        palette.gradientBottom
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {}
}