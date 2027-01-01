package com.olyalya.presentation.main.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = moonState.currentPhase.phaseIcon, fontSize = 32.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 12.dp))
                    Column {
                        Text(text = "🌙 Луна", style = WeatherTypography.TitleLarge, color = palette.onSurface, fontWeight = FontWeight.Bold)
                        Text(text = moonState.currentPhase.phaseName, style = WeatherTypography.BodyMedium, color = palette.onSurface.copy(alpha = 0.7f))
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "${moonState.currentPhase.illumination}%", style = WeatherTypography.HeadlineMedium.copy(color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold))
                    Text(text = "освещённости", style = WeatherTypography.Caption, color = palette.onSurface.copy(alpha = 0.5f))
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
                    time = moonState.currentPhase.moonrise?.let { java.time.OffsetDateTime.parse(it).toInstant().toEpochMilli().formatTime() } ?: "—",
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
                MoonTimeItem(
                    icon = "🌇",
                    label = "Закат",
                    time = moonState.currentPhase.moonset?.let { java.time.OffsetDateTime.parse(it).toInstant().toEpochMilli().formatTime() } ?: "—",
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Next 7 days phases
            Text(text = "На неделю вперёд", style = WeatherTypography.LabelLarge, color = palette.onSurface.copy(alpha = 0.7f))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                moonState.next7Days.forEach { phase ->
                    MoonPhaseSmallItem(phase = phase, modifier = Modifier.weight(1f))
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
            val path = androidx.compose.ui.graphics.Path()
            
            if (illuminatedFraction >= 0.5) {
                // More than half illuminated - draw circle minus dark crescent
                val darkFraction = 1f - illuminatedFraction
                path.addCircle(center.x, center.y, radius)

                val darkPath = androidx.compose.ui.graphics.Path()
                val xOffset = (darkFraction - 0.5f) * radius * 2f * (if (isWaxing) 1f else -1f)
                darkPath.addOval(
                    androidx.compose.ui.geometry.Rect(
                        center.x - radius + xOffset,
                        center.y - radius,
                        center.x + radius + xOffset,
                        center.y + radius
                    )
                )
                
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
            style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth = 4f)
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
        Text(text = phase.phaseName, style = WeatherTypography.Caption, color = Color.White.copy(alpha = 0.6f))
    }
}