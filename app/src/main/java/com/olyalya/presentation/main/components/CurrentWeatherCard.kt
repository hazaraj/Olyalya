package com.olyalya.presentation.main.components

import androidx.compose.animation.core.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.olyalya.data.model.CurrentWeatherUi
import com.olyalya.data.model.WeatherCondition
import com.olyalya.presentation.theme.WeatherColors
import com.olyalya.presentation.theme.WeatherTypography
import com.olyalya.util.DateExtensions.formatTime
import com.olyalya.util.TemperatureExtensions.formatTemp
import com.olyalya.util.WindExtensions.formatWindDirection

@Composable
fun CurrentWeatherCard(
    weather: CurrentWeatherUi,
    modifier: Modifier = Modifier
) {
    val palette = when (weather.weatherCondition) {
        WeatherCondition.SUNNY -> WeatherColors.Sunny
        WeatherCondition.CLOUDY -> WeatherColors.Cloudy
        WeatherCondition.RAINY -> WeatherColors.Rainy
        WeatherCondition.SNOWY -> WeatherColors.Snowy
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
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // City name
            Text(
                text = weather.cityName,
                style = WeatherTypography.TitleMedium,
                color = palette.onSurface.copy(alpha = 0.7f)
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            
            // Temperature
            Text(
                text = formatTemp(weather.temperature),
                style = WeatherTypography.DisplayLarge,
                color = palette.onSurface
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
            
            // Condition
            Text(
                text = weather.conditionDescription,
                style = WeatherTypography.HeadlineMedium,
                color = palette.primary
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
            
            // Feels like
            Text(
                text = "Ощущается как ${formatTemp(weather.feelsLike)}",
                style = WeatherTypography.BodyMedium,
                color = palette.onSurface.copy(alpha = 0.6f)
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 20.dp))
            
            // Weather icon
            AsyncImage(
                model = weather.iconUrl,
                contentDescription = weather.conditionDescription,
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier.size(120.dp)
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 20.dp))
            
            // Details row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DetailItem(
                    icon = "💧",
                    label = "Влажность",
                    value = "${weather.humidity}%",
                    palette = palette
                )
                DetailItem(
                    icon = "📊",
                    label = "Давление",
                    value = "${weather.pressure} гПа",
                    palette = palette
                )
                DetailItem(
                    icon = "💨",
                    label = "Ветер",
                    value = "${weather.windSpeed.toInt()} м/с ${formatWindDirection(weather.windDirection)}",
                    palette = palette
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Sunrise/Sunset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SunTimeItem(
                    icon = "🌅",
                    label = "Восход",
                    time = formatTime(weather.sunrise * 1000),
                    palette = palette
                )
                SunTimeItem(
                    icon = "🌇",
                    label = "Закат",
                    time = formatTime(weather.sunset * 1000),
                    palette = palette
                )
            }
        }
    }
}

@Composable
private fun DetailItem(
    icon: String,
    label: String,
    value: String,
    palette: com.olyalya.presentation.theme.WeatherPalette
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Text(text = icon, fontSize = 24.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(text = label, style = WeatherTypography.Caption, color = palette.onSurface.copy(alpha = 0.6f))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 2.dp))
        Text(text = value, style = WeatherTypography.LabelLarge, color = palette.onSurface, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SunTimeItem(
    icon: String,
    label: String,
    time: String,
    palette: com.olyalya.presentation.theme.WeatherPalette
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Text(text = icon, fontSize = 20.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 8.dp))
        Column {
            Text(text = label, style = WeatherTypography.Caption, color = palette.onSurface.copy(alpha = 0.6f))
            Text(text = time, style = WeatherTypography.LabelLarge, color = palette.onSurface, fontWeight = FontWeight.Medium)
        }
    }
}