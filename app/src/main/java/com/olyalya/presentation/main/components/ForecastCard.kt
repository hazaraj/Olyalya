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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olyalya.data.model.ForecastEntry
import com.olyalya.data.model.WeatherCondition
import com.olyalya.presentation.theme.WeatherColors
import com.olyalya.presentation.theme.WeatherTypography
import com.olyalya.util.formatShort
import com.olyalya.util.formatTemp
import com.olyalya.util.formatWindDirection
import coil.compose.AsyncImage

@Composable
fun ForecastCard(
    forecast: List<ForecastEntry>,
    modifier: Modifier = Modifier
) {
    val firstEntry = forecast.firstOrNull()
    val palette = when (firstEntry?.weather?.firstOrNull()?.main?.lowercase()) {
        "clear" -> WeatherColors.Sunny
        "clouds" -> WeatherColors.Cloudy
        "rain", "drizzle", "thunderstorm" -> WeatherColors.Rainy
        "snow" -> WeatherColors.Snowy
        else -> WeatherColors.Cloudy
    }
    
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
            // Header
            Text(
                text = "📅 Прогноз на 5 дней",
                style = WeatherTypography.TitleLarge,
                color = palette.onSurface,
                fontWeight = FontWeight.Bold
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Horizontal scroll for days
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                forecast.forEach { entry ->
                    ForecastDayItem(entry = entry, palette = palette)
                }
            }
        }
    }
}

@Composable
private fun ForecastDayItem(entry: ForecastEntry, palette: com.olyalya.presentation.theme.WeatherPalette) {
    val condition = entry.weather.firstOrNull()?.main?.lowercase() ?: "clear"
    val iconCode = entry.weather.firstOrNull()?.icon ?: "01d"
    val description = entry.weather.firstOrNull()?.description?.capitalize() ?: "Ясно"
    val date = entry.date
    
    val dayName = when (date.dayOfWeek) {
        java.time.DayOfWeek.MONDAY -> "Понедельник"
        java.time.DayOfWeek.TUESDAY -> "Вторник"
        java.time.DayOfWeek.WEDNESDAY -> "Среда"
        java.time.DayOfWeek.THURSDAY -> "Четверг"
        java.time.DayOfWeek.FRIDAY -> "Пятница"
        java.time.DayOfWeek.SATURDAY -> "Суббота"
        java.time.DayOfWeek.SUNDAY -> "Воскресенье"
    }
    
    val shortDay = when (date.dayOfWeek) {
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
        modifier = Modifier
            .width(120.dp)
            .padding(vertical = 8.dp)
            .background(palette.primary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(text = shortDay, style = WeatherTypography.LabelLarge, color = palette.onSurface, fontWeight = FontWeight.Bold)
        Text(text = dayName, style = WeatherTypography.Caption, color = palette.onSurface.copy(alpha = 0.5f))
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        
        // Weather icon
        AsyncImage(
            model = "https://openweathermap.org/img/wn/${iconCode}@2x.png",
            contentDescription = description,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier.size(60.dp)
        )
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        
        Text(
            text = description,
            style = WeatherTypography.BodySmall,
            color = palette.onSurface.copy(alpha = 0.7f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2
        )
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        
        // Temperature range
        Row(horizontalArrangement = Arrangement.Center) {
            Text(text = entry.main.temp_max.formatTemp(), style = WeatherTypography.TitleMedium.copy(color = palette.onSurface, fontWeight = FontWeight.Bold))
            Text(text = " / ", style = WeatherTypography.TitleMedium, color = palette.onSurface.copy(alpha = 0.3f))
            Text(text = entry.main.temp_min.formatTemp(), style = WeatherTypography.TitleMedium, color = palette.onSurface.copy(alpha = 0.7f))
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        
        // Precipitation chance
        if (entry.pop > 0) {
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "💧", fontSize = 14.sp)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 4.dp))
                Text(text = "${(entry.pop * 100).toInt()}%", style = WeatherTypography.Caption.copy(color = Color(0xFF64B5F6)), fontWeight = FontWeight.Medium)
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        
        // Wind
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "💨", fontSize = 12.sp)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 4.dp))
            Text(text = "${entry.wind.speed.toInt()} м/с ${(entry.wind.deg ?: 0).formatWindDirection()}", style = WeatherTypography.Caption, color = palette.onSurface.copy(alpha = 0.6f))
        }
    }
}