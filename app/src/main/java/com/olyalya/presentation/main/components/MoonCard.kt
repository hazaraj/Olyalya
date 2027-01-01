package com.olyalya.presentation.main.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olyalya.data.model.MoonPhaseData
import com.olyalya.data.model.MoonUiState
import com.olyalya.presentation.theme.WeatherColors
import com.olyalya.presentation.theme.WeatherTypography
import com.olyalya.util.formatTime

@Composable
fun MoonCard(
    moonState: MoonUiState,
    modifier: Modifier = Modifier
) {
    val palette = WeatherColors.Night
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.8f)),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = palette.surface.copy(alpha = 0.95f),
            contentColor = palette.onSurface
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header with current phase
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Text(text = moonState.currentPhase.phaseIcon, fontSize = 32.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 12.dp))
                    Column {
                        Text(text = "🌙 Луна", style = WeatherTypography.TitleLarge, color = palette.onSurface, fontWeight = FontWeight.Bold)
                        Text(text = moonState.currentPhase.phaseName, style = WeatherTypography.BodyMedium, color = palette.onSurface.copy(alpha = 0.7f))
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "${moonState.currentPhase.illumination}%", style = WeatherTypography.HeadlineMedium.copy(color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold), maxLines = 1)
                    Text(text = "освещённости", style = WeatherTypography.Caption, color = palette.onSurface.copy(alpha = 0.5f), maxLines = 1, softWrap = false)
                }
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Moon visual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                MoonVisual(phase = moonState.currentPhase.phase, size = 100.dp)
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Moonrise/Moonset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MoonTimeItem(
                    icon = "🌅",
                    label = "Восход",
                    time = moonState.currentPhase.moonrise?.let { runCatching { com.olyalya.data.model.parseNoaaDateTime(it).toInstant().toEpochMilli().formatTime() }.getOrDefault("—") } ?: "—",
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
                MoonTimeItem(
                    icon = "🌇",
                    label = "Закат",
                    time = moonState.currentPhase.moonset?.let { runCatching { com.olyalya.data.model.parseNoaaDateTime(it).toInstant().toEpochMilli().formatTime() }.getOrDefault("—") } ?: "—",
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Next 7 days phases
            Text(text = "На неделю вперёд", style = WeatherTypography.LabelLarge, color = palette.onSurface.copy(alpha = 0.7f))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                moonState.next7Days.forEach { phase ->
                    MoonPhaseSmallItem(phase = phase, modifier = Modifier.width(72.dp))
                }
            }
        }
    }
}

@Composable
private fun MoonVisual(phase: Double, size: androidx.compose.ui.unit.Dp) {
    val progress = phase
    
    androidx.compose.foundation.Canvas(modifier = Modifier.size(size)) {
        val center = androidx.compose.ui.geometry.Offset(size.toPx() / 2f, size.toPx() / 2f)
        val radius = size.toPx() / 2f
        
        // Draw moon phase
        // 0 = new moon (dark), 0.5 = full moon (bright), 1 = new moon
        val isWaxing = progress < 0.5
        val illuminatedFraction = (if (isWaxing) progress * 2 else (1 - progress) * 2).toFloat()
        
        // Dark circle base
        drawCircle(
            color = Color.White.copy(alpha = 0.1f),
            center = center,
            radius = radius
        )
        
        // Illuminated portion
        if (illuminatedFraction > 0.01) {
            if (illuminatedFraction >= 0.5) {
                // More than half illuminated - draw circle minus dark crescent
                val darkFraction = 1f - illuminatedFraction
                val xOffset = (darkFraction - 0.5f) * radius * 2f * (if (isWaxing) 1f else -1f)

                // This is simplified - in real implementation use proper path operations
                drawCircle(
                    color = Color(0xFFFFD54F),
                    center = center,
                    radius = radius
                )
                
                // Draw dark crescent overlay
                drawCircle(
                    color = Color(0xFF1A1A2E),
                    center = androidx.compose.ui.geometry.Offset(
                        center.x + (if (isWaxing) -xOffset else xOffset),
                        center.y
                    ),
                    radius = radius * (darkFraction * 2f).coerceIn(0f, 1f)
                )
            } else {
                // Less than half - draw crescent
                val crescentWidth = illuminatedFraction * radius * 2f
                drawCircle(
                    color = Color(0xFFFFD54F),
                    center = center,
                    radius = radius
                )
                drawCircle(
                    color = Color(0xFF1A1A2E),
                    center = androidx.compose.ui.geometry.Offset(
                        center.x + (if (isWaxing) crescentWidth - radius else radius - crescentWidth),
                        center.y
                    ),
                    radius = radius
                )
            }
        }
        
        // Subtle glow
        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = 0.1f),
            center = center,
            radius = radius * 1.1f,
            style = androidx.compose.ui.graphics.drawscope.Stroke(4f)
        )
    }
}

@Composable
private fun MoonTimeItem(
    icon: String,
    label: String,
    time: String,
    palette: com.olyalya.presentation.theme.WeatherPalette,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(text = icon, fontSize = 24.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(text = label, style = WeatherTypography.Caption, color = palette.onSurface.copy(alpha = 0.5f))
        Text(text = time, style = WeatherTypography.LabelLarge.copy(color = Color(0xFFFFD54F)), fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MoonPhaseSmallItem(phase: MoonPhaseData, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(vertical = 8.dp)
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Text(text = phase.phaseIcon, fontSize = 28.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(text = "${phase.illumination}%", style = WeatherTypography.Caption.copy(color = Color(0xFFFFD54F)), fontWeight = FontWeight.Medium)
        Text(
            text = shortPhaseName(phase.phase),
            style = WeatherTypography.Caption.copy(fontSize = 11.sp, lineHeight = 13.sp),
            color = Color.White.copy(alpha = 0.6f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )
    }
}

private fun shortPhaseName(phase: Double): String = when {
    phase < 0.03 || phase > 0.97 -> "Новая"
    phase < 0.22 -> "Раст."
    phase < 0.28 -> "1-я ч."
    phase < 0.47 -> "Раст."
    phase < 0.53 -> "Полн."
    phase < 0.72 -> "Убыв."
    phase < 0.78 -> "Посл. ч."
    else -> "Убыв."
}