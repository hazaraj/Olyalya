package com.olyalya.presentation.chart

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.olyalya.data.model.FiftyYearChartPoint
import com.olyalya.data.model.HistoricalAnomaly

@Composable
fun FiftyYearChart(
    chartPoints: List<FiftyYearChartPoint>,
    anomalies: List<HistoricalAnomaly>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        androidx.compose.ui.graphics.Canvas(modifier = Modifier.fillMaxSize()) {
            drawFiftyYearChart(chartPoints, anomalies)
        }
    }
}

private fun androidx.compose.ui.graphics.DrawScope.drawFiftyYearChart(
    points: List<FiftyYearChartPoint>,
    anomalies: List<HistoricalAnomaly>
) {
    if (points.size < 2) return
    
    val width = size.width
    val height = size.height
    val padding = 80f
    val chartWidth = width - 2 * padding
    val chartHeight = height - 2 * padding
    
    // Find temperature range
    val allTemps = points.flatMap { 
        listOfNotNull(it.maxTemp, it.minTemp, it.avgTemp) 
    }
    val minTemp = (allTemps.minOrNull() ?: 0f) - 5
    val maxTemp = (allTemps.maxOrNull() ?: 30f) + 5
    val tempRange = (maxTemp - minTemp).coerceAtLeast(1f)
    
    // Draw grid
    val gridColor = Color.Gray.copy(alpha = 0.15f)
    val gridPaint = Paint().apply {
        color = gridColor
        strokeWidth = 1f
    }
    
    // Horizontal grid lines (temperature)
    for (i in 0..6) {
        val y = padding + (i / 6f) * chartHeight
        drawLine(gridPaint, start = androidx.compose.ui.geometry.Offset(padding, y), end = androidx.compose.ui.geometry.Offset(width - padding, y))
    }
    
    // Vertical grid lines (years)
    val yearStep = max(1, points.size / 8)
    for (i in 0..8 step yearStep) {
        if (i < points.size) {
            val x = padding + (i / (points.size - 1).toFloat()) * chartWidth
            drawLine(gridPaint, start = androidx.compose.ui.geometry.Offset(x, padding), end = androidx.compose.ui.geometry.Offset(x, height - padding))
        }
    }
    
    // Datasets
    val datasets = listOf(
        ChartDatasetCompose(points.map { it.maxTemp }, Color(0xFFF44336), "max"),
        ChartDatasetCompose(points.map { it.avgTemp }, Color(0xFF43A047), "avg"),
        ChartDatasetCompose(points.map { it.minTemp }, Color(0xFF1E88E5), "min")
    )
    
    datasets.forEach { dataset ->
        val path = Path()
        var first = true
        
        points.forEachIndexed { index, _ ->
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
        
        val paint = Paint().apply {
            color = dataset.color
            strokeWidth = 2f
            style = androidx.compose.ui.graphics.PaintingStyle.Stroke
        }
        drawPath(path, paint)
    }
    
    // Draw anomaly markers
    val anomalyPaint = Paint().apply {
        color = Color(0xFFFFC107)
        style = androidx.compose.ui.graphics.PaintingStyle.Fill
    }
    
    val anomalyIndices = anomalies.map { points.indexOfFirst { it.year == it.year } }.filter { it >= 0 }
    
    anomalyIndices.forEach { index ->
        val point = points[index]
        point.avgTemp?.let { value ->
            val x = padding + (index / (points.size - 1).toFloat()) * chartWidth
            val y = padding + chartHeight - ((value - minTemp) / tempRange) * chartHeight
            
            // Draw diamond marker
            val path = Path()
            val size = 10f
            path.moveTo(x, y - size)
            path.lineTo(x + size, y)
            path.lineTo(x, y + size)
            path.lineTo(x - size, y)
            path.close()
            drawPath(path, anomalyPaint)
            
            // Outline
            val outlinePaint = Paint().apply {
                color = Color.White
                style = androidx.compose.ui.graphics.PaintingStyle.Stroke
                strokeWidth = 1.5f
            }
            drawPath(path, outlinePaint)
        }
    }
    
    // Y-axis labels
    val textStyle = androidx.compose.ui.text.TextStyle(
        color = Color.DarkGray.copy(alpha = 0.7f),
        fontSize = 20.sp
    )
    
    for (i in 0..6) {
        val temp = maxTemp - (i * tempRange / 6)
        val y = padding + (i / 6f) * chartHeight
        val text = "${temp.toInt()}°"
        drawText(
            text = androidx.compose.ui.text.AnnotatedString(text),
            offset = androidx.compose.ui.geometry.Offset(8f, y - 10f),
            style = textStyle
        )
    }
    
    // X-axis labels (years)
    val xLabelStyle = androidx.compose.ui.text.TextStyle(
        color = Color.DarkGray.copy(alpha = 0.7f),
        fontSize = 20.sp
    )
    
    val step = max(1, points.size / 8)
    points.forEachIndexed { index, point ->
        if (index % step == 0 || index == points.size - 1) {
            val x = padding + (index / (points.size - 1).toFloat()) * chartWidth
            val text = "${point.year}"
            drawText(
                text = androidx.compose.ui.text.AnnotatedString(text),
                offset = androidx.compose.ui.geometry.Offset(x - 15f, height - padding + 10f),
                style = xLabelStyle
            )
        }
    }
    
    // Legend for anomalies
    if (anomalyIndices.isNotEmpty()) {
        val legendStyle = androidx.compose.ui.text.TextStyle(
            color = Color(0xFFFFC107),
            fontSize = 20.sp
        )
        drawText(
            text = androidx.compose.ui.text.AnnotatedString("◆ Аномалия"),
            offset = androidx.compose.ui.geometry.Offset(width - 140f, padding - 30f),
            style = legendStyle
        )
    }
}

data class ChartDatasetCompose(
    val values: List<Float?>,
    val color: Color,
    val name: String
)