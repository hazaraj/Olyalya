package com.olyalya.presentation.main.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.olyalya.data.model.KpForecastEntry
import com.olyalya.data.model.SpaceWeatherUiState
import com.olyalya.data.model.StormLevel
import com.olyalya.presentation.theme.WeatherColors
import com.olyalya.presentation.theme.WeatherTypography
import com.olyalya.util.formatTemp

@Composable
fun SpaceWeatherCard(
    spaceWeather: SpaceWeatherUiState,
    modifier: Modifier = Modifier
) {
    val palette = WeatherColors.Cloudy // Cosmic theme uses dark colors
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.8f)),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = Color(0xFF1A1A2E).copy(alpha = 0.95f),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "☄️ Космическая погода",
                    style = WeatherTypography.TitleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = spaceWeather.currentStormLevel.label,
                    style = WeatherTypography.LabelLarge.copy(color = spaceWeather.currentStormLevel.color),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Kp Gauge
            KpGauge(kp = spaceWeather.currentKp, stormLevel = spaceWeather.currentStormLevel)
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Active Alerts
            if (spaceWeather.activeAlerts.isNotEmpty()) {
                AlertsSection(alerts = spaceWeather.activeAlerts)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            }
            
            // 3-Day Kp Forecast
            KpForecastSection(forecast = spaceWeather.kpForecast)
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            
            // Solar Wind
            SolarWindSection(solarWind = spaceWeather.solarWind)
        }
    }
}

@Composable
private fun KpGauge(kp: Double, stormLevel: StormLevel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Custom gauge using Box with progress
        Box(
            modifier = Modifier
                .size(120.dp)
                .padding(top = 8.dp)
        ) {
            // Background circle
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val center = androidx.compose.ui.geometry.Offset(this.size.width / 2f, this.size.height / 2f)
                val strokeWidth = this.size.minDimension * 0.07f
                val radius = this.size.minDimension / 2f - strokeWidth
                
                // Background track
                drawArc(
                    color = Color.White.copy(alpha = 0.1f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth),
                    topLeft = center - androidx.compose.ui.geometry.Offset(radius, radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
                )

                // Progress arc
                val progress = (kp / 9.0).coerceIn(0.0, 1.0).toFloat()
                drawArc(
                    color = stormLevel.color,
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth),
                    topLeft = center - androidx.compose.ui.geometry.Offset(radius, radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
                )
            }
            
            // Center value
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format("%.1f", kp),
                        style = WeatherTypography.DisplayMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                    Text(text = "Kp-индекс", style = WeatherTypography.Caption.copy(color = Color.White.copy(alpha = 0.6f)))
                }
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        
        Text(
            text = stormLevel.description,
            style = WeatherTypography.BodyMedium,
            color = stormLevel.color,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun AlertsSection(alerts: List<com.olyalya.data.model.SpaceWeatherAlert>) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = "⚠️ Активные алерты", style = WeatherTypography.LabelLarge, color = Color(0xFFFFC107))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        
        alerts.take(3).forEach { alert ->
            AlertItem(alert = alert)
        }
        
        if (alerts.size > 3) {
            Text(
                text = "И ещё ${alerts.size - 3}...",
                style = WeatherTypography.Caption,
                color = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun AlertItem(alert: com.olyalya.data.model.SpaceWeatherAlert) {
    val (icon, color) = when (alert.severity) {
        com.olyalya.data.model.AlertSeverity.HIGH -> "🔴" to Color(0xFFF44336)
        com.olyalya.data.model.AlertSeverity.MEDIUM -> "🟠" to Color(0xFFFF9800)
        com.olyalya.data.model.AlertSeverity.LOW -> "🟡" to Color(0xFFFFC107)
        else -> "ℹ️" to Color(0xFF64B5F6)
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 20.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 8.dp))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = alert.productId,
                style = WeatherTypography.LabelLarge.copy(color = color, fontWeight = FontWeight.Medium)
            )
            Text(
                text = alert.message.take(100) + (if (alert.message.length > 100) "..." else ""),
                style = WeatherTypography.BodySmall.copy(color = Color.White.copy(alpha = 0.7f)),
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KpForecastSection(forecast: List<KpForecastEntry>) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = "📊 Прогноз Kp (3 дня)", style = WeatherTypography.LabelLarge, color = Color(0xFF64B5F6))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Group by day and show max Kp per day (только предсказанные дни)
            val predicted = forecast.filter { it.isForecast }
            val source = if (predicted.isNotEmpty()) predicted else forecast
            source.groupBy { it.date }.entries.sortedBy { it.key }.take(3).forEach { (date, entries) ->
                val maxKp = entries.maxByOrNull { it.kp }?.kp ?: 0.0
                val maxStormLevel = entries.maxByOrNull { it.kp }?.stormLevel ?: com.olyalya.data.model.StormLevel.QUIET
                val isForecast = entries.any { it.isForecast }
                
                ForecastDayItem(
                    date = date,
                    maxKp = maxKp,
                    stormLevel = maxStormLevel,
                    isForecast = isForecast,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ForecastDayItem(
    date: java.time.LocalDate,
    maxKp: Double,
    stormLevel: StormLevel,
    isForecast: Boolean,
    modifier: Modifier = Modifier
) {
    val dayName = when (date.dayOfWeek) {
        java.time.DayOfWeek.MONDAY -> "Пн"
        java.time.DayOfWeek.TUESDAY -> "Вт"
        java.time.DayOfWeek.WEDNESDAY -> "Ср"
        java.time.DayOfWeek.THURSDAY -> "Чт"
        java.time.DayOfWeek.FRIDAY -> "Пт"
        java.time.DayOfWeek.SATURDAY -> "Сб"
        java.time.DayOfWeek.SUNDAY -> "Вс"
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(vertical = 8.dp)
            .background(
                Color.White.copy(alpha = if (isForecast) 0.05f else 0.1f),
                RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        Text(text = dayName, style = WeatherTypography.Caption, color = Color.White.copy(alpha = 0.6f))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(text = "${date.dayOfMonth}.${date.monthValue}", style = WeatherTypography.BodySmall, color = Color.White.copy(alpha = 0.7f))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = String.format("%.1f", maxKp),
            style = WeatherTypography.HeadlineMedium.copy(color = stormLevel.color, fontWeight = FontWeight.Bold)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 2.dp))
        Text(
            text = stormLevel.label,
            style = WeatherTypography.Caption.copy(fontSize = 11.sp),
            color = stormLevel.color,
            maxLines = 1,
            softWrap = false
        )
        if (isForecast) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
            Text(text = "Прогноз", style = WeatherTypography.Caption.copy(color = Color(0xFF64B5F6)), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun SolarWindSection(solarWind: com.olyalya.data.model.SolarWindData?) {
    solarWind?.let { sw ->
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "☀️ Солнечный ветер", style = WeatherTypography.LabelLarge, color = Color(0xFFFFD54F))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SolarWindItem(label = "Скорость", value = "${sw.speed?.toInt() ?: 0} км/с", icon = "💨", modifier = Modifier.weight(1f))
                SolarWindItem(label = "Плотность", value = "${sw.density?.formatTemp() ?: "0"} п/см³", icon = "🔬", modifier = Modifier.weight(1f))
                SolarWindItem(label = "Bz", value = "${sw.bz?.formatTemp() ?: "0"} нТл", icon = sw.bz?.let { if (it < 0) "🔻" else "🔺" } ?: "➖", modifier = Modifier.weight(1f))
                SolarWindItem(label = "Bt", value = "${sw.bt?.toInt() ?: 0} нТл", icon = "🧲", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SolarWindItem(label: String, value: String, icon: String, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(text = icon, fontSize = 24.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(
            text = label,
            style = WeatherTypography.Caption.copy(fontSize = 11.sp),
            color = Color.White.copy(alpha = 0.5f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1
        )
        Text(
            text = value,
            style = WeatherTypography.LabelLarge.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = Color.White,
            fontWeight = FontWeight.Medium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2
        )
    }
}