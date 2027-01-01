package com.olyalya.presentation.main.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.navigation.NavController
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olyalya.data.model.HistoricalWeatherUi
import com.olyalya.data.model.WeatherCondition
import com.olyalya.presentation.theme.WeatherColors
import com.olyalya.presentation.theme.WeatherTypography
import com.olyalya.util.formatRussian
import com.olyalya.util.formatTemp
import com.olyalya.util.formatTempDiff

@Composable
fun HistoricalComparisonCard(
    currentWeather: com.olyalya.data.model.CurrentWeatherUi,
    historicalWeather: HistoricalWeatherUi?,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val palette = when (currentWeather.weatherCondition) {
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
                    text = "Сравнение с 1975 годом",
                    style = WeatherTypography.TitleLarge,
                    color = palette.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = historicalWeather?.date?.formatRussian() ?: "—",
                    style = WeatherTypography.Caption,
                    color = palette.onSurface.copy(alpha = 0.5f),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            if (historicalWeather != null && historicalWeather.hasData) {
                ComparisonContent(currentWeather, historicalWeather, palette, navController)
            } else {
                NoDataContent(palette)
            }
        }
    }
}

@Composable
private fun ComparisonContent(
    current: com.olyalya.data.model.CurrentWeatherUi,
    historical: HistoricalWeatherUi,
    palette: com.olyalya.presentation.theme.WeatherPalette,
    navController: NavController
) {
    val tempDiff = current.temperature - (historical.avgTemp ?: current.temperature)
    
    Column {
        // Temperature comparison
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ComparisonColumn(
                label = "Сейчас",
                value = current.temperature.formatTemp(),
                subtitle = current.conditionDescription,
                isHighlighted = tempDiff > 0,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
            
            // Delta indicator
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .width(4.dp)
                    .fillMaxHeight()
            ) {
                // Vertical line with delta
            }
            
            ComparisonColumn(
                label = "1975 год",
                value = historical.avgTemp!!.formatTemp(),
                subtitle = "Средняя за день",
                isHighlighted = tempDiff < 0,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
        
        // Delta card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val deltaColor = when {
                tempDiff > 2 -> Color(0xFFE53935) // Warmer - red
                tempDiff < -2 -> Color(0xFF1E88E5) // Cooler - blue
                else -> Color(0xFF43A047) // Similar - green
            }
            
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        tempDiff > 0 -> "📈"
                        tempDiff < 0 -> "📉"
                        else -> "➡️"
                    },
                    fontSize = 24.sp
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 8.dp))
                Text(
                    text = "Разница: ${tempDiff.formatTempDiff()}",
                    style = WeatherTypography.TitleMedium.copy(
                        color = deltaColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
        
        // Navigate to 50-year chart
        Button(
            onClick = { navController.navigate("fifty_year_chart/${java.time.LocalDate.now().monthValue}/${java.time.LocalDate.now().dayOfMonth}") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary.copy(alpha = 0.2f),
                contentColor = palette.primary
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "📊", fontSize = 20.sp)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 8.dp))
                Text(
                    text = "График за 50 лет для этого дня",
                    style = WeatherTypography.LabelLarge.copy(fontWeight = FontWeight.Medium)
                )
            }
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
        
        // Additional metrics comparison
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            if (historical.precipitation != null) {
                MetricComparison(
                    label = "Осадки",
                    current = "${current.humidity}% влажн.",
                    historical = "${historical.precipitation!!.toInt()} мм",
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
            if (historical.windSpeed != null) {
                MetricComparison(
                    label = "Ветер",
                    current = "${current.windSpeed.toInt()} м/с",
                    historical = "${historical.windSpeed!!.toInt()} м/с",
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
            if (historical.pressure != null) {
                MetricComparison(
                    label = "Давление",
                    current = "${current.pressure} гПа",
                    historical = "${historical.pressure!!.toInt()} гПа",
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ComparisonColumn(
    label: String,
    value: String,
    subtitle: String,
    isHighlighted: Boolean,
    palette: com.olyalya.presentation.theme.WeatherPalette,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(text = label, style = WeatherTypography.LabelLarge, color = palette.onSurface.copy(alpha = 0.6f))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = value,
            style = WeatherTypography.DisplayMedium.copy(
                color = if (isHighlighted) palette.primary else palette.onSurface,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(
            text = subtitle,
            style = WeatherTypography.BodyMedium,
            color = palette.onSurface.copy(alpha = 0.5f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun MetricComparison(
    label: String,
    current: String,
    historical: String,
    palette: com.olyalya.presentation.theme.WeatherPalette,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(vertical = 8.dp, horizontal = 2.dp)
    ) {
        Text(
            text = label,
            style = WeatherTypography.Caption,
            color = palette.onSurface.copy(alpha = 0.5f),
            maxLines = 1
        )
        Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(
            text = current,
            style = WeatherTypography.LabelLarge.copy(fontSize = 13.sp, lineHeight = 16.sp),
            color = palette.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2
        )
        Text(
            text = historical,
            style = WeatherTypography.Caption,
            color = palette.onSurface.copy(alpha = 0.7f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun NoDataContent(palette: com.olyalya.presentation.theme.WeatherPalette) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "📊", fontSize = 48.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = "Исторические данные недоступны",
            style = WeatherTypography.BodyLarge,
            color = palette.onSurface.copy(alpha = 0.6f)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(
            text = "Используются климатические нормы",
            style = WeatherTypography.Caption,
            color = palette.onSurface.copy(alpha = 0.4f)
        )
    }
}