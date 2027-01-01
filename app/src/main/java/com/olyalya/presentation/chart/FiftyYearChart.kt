package com.olyalya.presentation.chart

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.max
import androidx.compose.ui.graphics.toArgb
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
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            drawFiftyYearChart(chartPoints, anomalies)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFiftyYearChart(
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
    }.map { it.toFloat() }
    val minTemp = (allTemps.minOrNull() ?: 0f) - 5
    val maxTemp = (allTemps.maxOrNull() ?: 30f) + 5
    val tempRange = (maxTemp - minTemp).coerceAtLeast(1f)

    // Draw grid
    val gridColor = Color.Gray.copy(alpha = 0.15f)

    // Horizontal grid lines (temperature)
    for (i in 0..6) {
        val y = padding + (i / 6f) * chartHeight
        drawLine(gridColor, start = androidx.compose.ui.geometry.Offset(padding, y), end = androidx.compose.ui.geometry.Offset(width - padding, y), strokeWidth = 1f)
    }

    // Vertical grid lines (years)
    val yearStep = max(1, points.size / 8)
    for (i in 0..8 step yearStep) {
        if (i < points.size) {
            val x = padding + (i / (points.size - 1).toFloat()) * chartWidth
            drawLine(gridColor, start = androidx.compose.ui.geometry.Offset(x, padding), end = androidx.compose.ui.geometry.Offset(x, height - padding), strokeWidth = 1f)
        }
    }
    
    // Datasets
    val datasets = listOf(
        FiftyYearChartDataset(points.map { it.maxTemp?.toFloat() }, Color(0xFFF44336), "max"),
        FiftyYearChartDataset(points.map { it.avgTemp?.toFloat() }, Color(0xFF43A047), "avg"),
        FiftyYearChartDataset(points.map { it.minTemp?.toFloat() }, Color(0xFF1E88E5), "min")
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
        
        drawPath(path, dataset.color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
    }

    // Draw anomaly markers
    val anomalyColor = Color(0xFFFFC107)

    val anomalyIndices = anomalies.map { anomaly -> points.indexOfFirst { it.year == anomaly.year } }.filter { it >= 0 }

    anomalyIndices.forEach { index ->
        val point = points[index]
        point.avgTemp?.let { value ->
            val x = padding + (index / (points.size - 1).toFloat()) * chartWidth
            val y = padding + chartHeight - ((value.toFloat() - minTemp) / tempRange) * chartHeight

            // Draw diamond marker
            val path = Path()
            val size = 10f
            path.moveTo(x, y - size)
            path.lineTo(x + size, y)
            path.lineTo(x, y + size)
            path.lineTo(x - size, y)
            path.close()
            drawPath(path, anomalyColor)

            // Outline
            drawPath(path, Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
        }
    }
    
    // Y-axis labels
    val textPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = Color.DarkGray.copy(alpha = 0.7f).toArgb()
        textSize = 20f
    }

    for (i in 0..6) {
        val temp = maxTemp - (i * tempRange / 6)
        val y = padding + (i / 6f) * chartHeight
        val text = "${temp.toInt()}°"
        drawContext.canvas.nativeCanvas.drawText(text, 8f, y - 10f + textPaint.textSize, textPaint)
    }

    // X-axis labels (years)
    val step = max(1, points.size / 8)
    points.forEachIndexed { index, point ->
        if (index % step == 0 || index == points.size - 1) {
            val x = padding + (index / (points.size - 1).toFloat()) * chartWidth
            val text = "${point.year}"
            drawContext.canvas.nativeCanvas.drawText(text, x - 15f, height - padding + 10f + textPaint.textSize, textPaint)
        }
    }

    // Legend for anomalies
    if (anomalyIndices.isNotEmpty()) {
        val legendPaint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = Color(0xFFFFC107).toArgb()
            textSize = 20f
        }
        drawContext.canvas.nativeCanvas.drawText("◆ Аномалия", width - 140f, padding - 30f + legendPaint.textSize, legendPaint)
    }
}

data class FiftyYearChartDataset(
    val values: List<Float?>,
    val color: Color,
    val name: String
)