package com.olyalya.presentation.main.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.olyalya.data.model.ChartRange
import com.olyalya.data.model.TemperatureTrendPoint
import com.olyalya.data.model.WeatherCondition
import com.olyalya.presentation.theme.WeatherColors
import com.olyalya.presentation.theme.WeatherTypography
import com.olyalya.util.DateExtensions.formatShortDate

@Composable
fun TemperatureTrendChart(
    trendPoints: List<TemperatureTrendPoint>,
    selectedRange: ChartRange,
    onRangeChange: (ChartRange) -> Unit,
    currentCondition: WeatherCondition,
    modifier: Modifier = Modifier
) {
    val palette = when (currentCondition) {
        WeatherCondition.SUNNY -> WeatherColors.Sunny
        WeatherCondition.CLOUDY -> WeatherColors.Cloudy
        WeatherCondition.RAINY -> WeatherColors.Rainy
        WeatherCondition.SNOWY -> WeatherColors.Snowy
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = palette.surface.copy(alpha = 0.95f),
            contentColor = palette.onSurface
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header with range selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Тренд температуры",
                    style = WeatherTypography.TitleLarge,
                    color = palette.onSurface,
                    fontWeight = FontWeight.Bold
                )
                
                // Range selector
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ChartRange.values().forEach { range ->
                        val isSelected = range == selectedRange
                        androidx.compose.material3.TextButton(
                            onClick = { onRangeChange(range) },
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                contentColor = if (isSelected) palette.onPrimary else palette.onSurface.copy(alpha = 0.7f),
                                containerColor = if (isSelected) palette.primary else Color.Transparent
                            )
                        ) {
                            Text(text = range.toString(), style = WeatherTypography.LabelLarge)
                        }
                    }
                }
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Mini chart area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (trendPoints.isNotEmpty()) {
                    MiniChartCanvas(
                        points = trendPoints,
                        palette = palette,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "Нет данных для графика",
                        style = WeatherTypography.BodyMedium,
                        color = palette.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            
            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = Color(0xFFE53935), label = "Текущий год", palette = palette)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 24.dp))
                LegendItem(color = Color(0xFF1E88E5), label = "1975 год", palette = palette)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 24.dp))
                LegendItem(color = Color(0xFF43A047), label = "Климат. норма", palette = palette)
            }
        }
    }
}

@Composable
private fun MiniChartCanvas(
    points: List<TemperatureTrendPoint>,
    palette: com.olyalya.presentation.theme.WeatherPalette,
    modifier: Modifier
) {
    androidx.compose.ui.graphics.Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val padding = 40f
        val chartWidth = width - 2 * padding
        val chartHeight = height - 2 * padding
        
        if (points.size < 2) return@Canvas
        
        // Find min/max temps for scaling
        val allTemps = points.flatMap { 
            listOfNotNull(it.currentYearAvg, it.historicalAvg, it.climatologyAvg) 
        }
        val minTemp = allTemps.minOrNull() ?: 0f
        val maxTemp = allTemps.maxOrNull() ?: 30f
        val tempRange = (maxTemp - minTemp).coerceAtLeast(1f)
        
        // Draw grid lines
        val gridPaint = androidx.compose.ui.graphics.Paint().apply {
            color = palette.onSurface.copy(alpha = 0.1f)
            strokeWidth = 1f
        }
        
        for (i in 0..4) {
            val y = padding + (i / 4f) * chartHeight
            drawLine(gridPaint, start = androidx.compose.ui.geometry.Offset(padding, y), end = androidx.compose.ui.geometry.Offset(width - padding, y))
        }
        
        // Draw datasets
        val datasets = listOf(
            ChartDataset(points.map { it.currentYearAvg }, Color(0xFFE53935), "current"),
            ChartDataset(points.map { it.historicalAvg }, Color(0xFF1E88E5), "historical"),
            ChartDataset(points.map { it.climatologyAvg }, Color(0xFF43A047), "climatology")
        )
        
        datasets.forEach { dataset ->
            val path = androidx.compose.ui.graphics.Path()
            var first = true
            
            points.forEachIndexed { index, point ->
                val value = dataset.values[index]
                if (value != null) {
                    val x = padding + (index / (points.size - 1).toFloat()) * chartWidth
                    val y = padding + chartHeight - ((value - minTemp) / tempRange) * chartHeight
                    
                    if (first) {
                        path.moveTo(x, y)
                        first = false
                    } else {
                        path.lineTo(x, y)
                    }
                }
            }
            
            val paint = androidx.compose.ui.graphics.Paint().apply {
                color = dataset.color
                strokeWidth = 2f
                style = androidx.compose.ui.graphics.PaintingStyle.Stroke
            }
            drawPath(path, paint)
        }
        
        // Draw points for current year
        val pointPaint = androidx.compose.ui.graphics.Paint().apply {
            color = Color(0xFFE53935)
            style = androidx.compose.ui.graphics.PaintingStyle.Fill
        }
        
        points.forEachIndexed { index, point ->
            point.currentYearAvg?.let { value ->
                val x = padding + (index / (points.size - 1).toFloat()) * chartWidth
                val y = padding + chartHeight - ((value - minTemp) / tempRange) * chartHeight
                drawCircle(pointPaint, center = androidx.compose.ui.geometry.Offset(x, y), radius = 4f)
            }
        }
        
        // Temperature labels on Y axis
        val textPaint = androidx.compose.ui.graphics.Paint().apply {
            color = palette.onSurface.copy(alpha = 0.5f)
            textSize = 24f
        }
        
        for (i in 0..4) {
            val temp = maxTemp - (i * tempRange / 4)
            val y = padding + (i / 4f) * chartHeight
            val text = "${temp.toInt()}°"
            val textMeasurer = androidx.compose.ui.text.TextMeasurer
            // Simplified - just draw at fixed positions
            drawText(
                text = androidx.compose.ui.text.AnnotatedString(text),
                offset = androidx.compose.ui.geometry.Offset(4f, y - 12f),
                style = androidx.compose.ui.text.TextStyle(
                    color = palette.onSurface.copy(alpha = 0.5f),
                    fontSize = 20.sp
                )
            )
        }
    }
}

data class ChartDataset(
    val values: List<Float?>,
    val color: Color,
    val name: String
)

@Composable
private fun LegendItem(color: Color, label: String, palette: com.olyalya.presentation.theme.WeatherPalette) {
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
        Text(text = label, style = WeatherTypography.Caption, color = palette.onSurface.copy(alpha = 0.7f))
    }
}