package com.olyalya.presentation.chart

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olyalya.data.model.FiftyYearChartPoint
import com.olyalya.presentation.chart.FiftyYearChart
import com.olyalya.presentation.theme.WeatherTypography
import com.olyalya.util.formatTempOneDecimal
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FiftyYearChartScreen(month: Int, dayOfMonth: Int) {
    val viewModel: FiftyYearChartViewModel = hiltViewModel()
    val state by viewModel.chartState.collectAsState()
    
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text(
                text = "График за 50 лет: ${dayOfMonth}.${month}",
                style = WeatherTypography.HeadlineLarge,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
        }
        
        // Chart
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = Color(0xFFE53935), label = "Макс. температура")
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 24.dp))
                    LegendItem(color = Color(0xFF1E88E5), label = "Мин. температура")
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 24.dp))
                    LegendItem(color = Color(0xFF43A047), label = "Средняя температура")
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 24.dp))
                    LegendItem(color = Color(0xFFFFC107), label = "Аномалия")
                }
                
                // Full-screen chart
                FiftyYearChart(
                    chartPoints = state.points,
                    anomalies = state.anomalies,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
        
        // Anomalies list
        if (state.anomalies.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Аномалии за 50 лет", style = WeatherTypography.TitleLarge, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    
                    state.anomalies.forEach { anomaly ->
                        AnomalyItem(anomaly = anomaly)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnomalyItem(anomaly: com.olyalya.data.model.HistoricalAnomaly) {
    val (icon, color) = when (anomaly.anomalyType) {
        com.olyalya.data.model.AnomalyType.EXTREME_HEAT -> "🔥" to Color(0xFFF44336)
        com.olyalya.data.model.AnomalyType.EXTREME_COLD -> "❄️" to Color(0xFF64B5F6)
        com.olyalya.data.model.AnomalyType.HEAVY_PRECIP -> "🌊" to Color(0xFF1E88E5)
        com.olyalya.data.model.AnomalyType.MAGNETIC_STORM -> "☄️" to Color(0xFFFF9800)
        com.olyalya.data.model.AnomalyType.RECORD_HIGH -> "📈" to Color(0xFF43A047)
        com.olyalya.data.model.AnomalyType.RECORD_LOW -> "📉" to Color(0xFFE57373)
        else -> "⚠️" to Color(0xFF90A4AE)
    }
    
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, fontSize = 24.sp)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 12.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${anomaly.year} г. — ${anomaly.description}",
                    style = WeatherTypography.BodyMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Темп: ${anomaly.value.formatTempOneDecimal()} (норма: ${anomaly.mean.formatTempOneDecimal()})",
                    style = WeatherTypography.Caption,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, androidx.compose.foundation.shape.CircleShape)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 6.dp))
        Text(text = label, style = WeatherTypography.Caption, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}