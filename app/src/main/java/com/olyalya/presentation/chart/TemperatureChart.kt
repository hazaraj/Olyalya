package com.olyalya.presentation.chart

import android.graphics.Color
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.olyalya.data.model.TemperatureTrendPoint
import com.olyalya.util.DateExtensions.formatShortDate
import java.time.LocalDate

@Composable
fun TemperatureChart(
    trendPoints: List<TemperatureTrendPoint>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    AndroidView(
        factory = { ctx ->
            LineChart(ctx).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
                setupChart()
            }
        },
        update = { chart ->
            updateChart(chart, trendPoints)
        },
        modifier = modifier.fillMaxSize()
    )
    
    DisposableEffect(trendPoints) {
        onDispose {
            // Cleanup if needed
        }
    }
}

private fun LineChart.setupChart() {
    // Basic setup
    description.enabled = false
    setTouchEnabled(true)
    isDragEnabled = true
    setScaleEnabled(true)
    setPinchZoom(true)
    setDrawGridBackground(false)
    setDrawBorders(false)
    legend.enabled = false // We use custom legend
    
    // X Axis
    xAxis.apply {
        position = XAxis.XAxisPosition.BOTTOM
        granularity = 1f
        setDrawGridLines(false)
        setDrawAxisLine(true)
        axisLineColor = Color.GRAY
        textColor = Color.DKGRAY
        textSize = 10f
        valueFormatter = object : ValueFormatter() {
            override fun getAxisLabel(value: Float, axis: XAxis?): String {
                // Will be set dynamically in updateChart
                return ""
            }
        }
    }
    
    // Y Axis (left)
    axisLeft.apply {
        setDrawGridLines(true)
        gridColor = Color.LTGRAY
        gridLineWidth = 0.5f
        setDrawAxisLine(false)
        textColor = Color.DKGRAY
        textSize = 10f
        axisMinimum = -30f
        axisMaximum = 40f
        valueFormatter = object : ValueFormatter() {
            override fun getAxisLabel(value: Float, axis: YAxis?): String {
                return "${value.toInt()}°"
            }
        }
    }
    
    // Y Axis (right) - disable
    axisRight.enabled = false
    
    // Animations
    animateX(1500)
    animateY(1500)
}

private fun updateChart(chart: LineChart, trendPoints: List<TemperatureTrendPoint>) {
    if (trendPoints.isEmpty()) {
        chart.data = null
        chart.invalidate()
        return
    }
    
    val dataSets = mutableListOf<LineDataSet>()
    
    // Dataset 1: Current year
    val currentEntries = mutableListOf<Entry>()
    trendPoints.forEachIndexed { index, point ->
        point.currentYearAvg?.let { temp ->
            currentEntries.add(Entry(index.toFloat(), temp.toFloat()))
        }
    }
    if (currentEntries.isNotEmpty()) {
        dataSets.add(createDataSet(currentEntries, "Текущий год", Color.parseColor("#E53935"), true))
    }
    
    // Dataset 2: Historical (1975)
    val historicalEntries = mutableListOf<Entry>()
    trendPoints.forEachIndexed { index, point ->
        point.historicalAvg?.let { temp ->
            historicalEntries.add(Entry(index.toFloat(), temp.toFloat()))
        }
    }
    if (historicalEntries.isNotEmpty()) {
        dataSets.add(createDataSet(historicalEntries, "1975 год", Color.parseColor("#1E88E5"), false))
    }
    
    // Dataset 3: Climatology
    val climatologyEntries = mutableListOf<Entry>()
    trendPoints.forEachIndexed { index, point ->
        point.climatologyAvg?.let { temp ->
            climatologyEntries.add(Entry(index.toFloat(), temp.toFloat()))
        }
    }
    if (climatologyEntries.isNotEmpty()) {
        dataSets.add(createDataSet(climatologyEntries, "Климат. норма", Color.parseColor("#43A047"), false))
    }
    
    // Set X axis labels
    val labels = trendPoints.map { formatShortDate(it.date) }.toTypedArray()
    chart.xAxis.valueFormatter = object : ValueFormatter() {
        override fun getAxisLabel(value: Float, axis: XAxis?): String {
            val index = value.toInt()
            return if (index in labels.indices) labels[index] else ""
        }
    }
    chart.xAxis.labelCount = labels.size.coerceAtMost(7)
    chart.xAxis.granularity = 1f
    
    // Update data
    chart.data = LineData(*dataSets.toTypedArray())
    chart.invalidate()
}

private fun createDataSet(
    entries: List<Entry>,
    label: String,
    color: Int,
    drawCircles: Boolean
): LineDataSet {
    return LineDataSet(entries, label).apply {
        setColor(color)
        setCircleColor(color)
        lineWidth = 2.5f
        circleRadius = if (drawCircles) 4f else 0f
        setDrawCircles(drawCircles)
        setDrawValues(false)
        mode = LineDataSet.Mode.CUBIC_BEZIER
        cubicIntensity = 0.2f
        setDrawFilled(false)
        setHighlightEnabled(true)
        highlightColor = Color.WHITE
        highlightLineWidth = 1f
    }
}

@Composable
fun TemperatureChartSimple(
    trendPoints: List<TemperatureTrendPoint>,
    modifier: Modifier = Modifier
) {
    // Simplified Compose Canvas version for better integration
    Box(modifier = modifier.fillMaxSize()) {
        androidx.compose.ui.graphics.Canvas(modifier = Modifier.fillMaxSize()) {
            drawTemperatureChart(trendPoints)
        }
    }
}

private fun androidx.compose.ui.graphics.DrawScope.drawTemperatureChart(points: List<TemperatureTrendPoint>) {
    if (points.size < 2) return
    
    val width = size.width
    val height = size.height
    val padding = 60f
    val chartWidth = width - 2 * padding
    val chartHeight = height - 2 * padding
    
    // Find temperature range
    val allTemps = points.flatMap { 
        listOfNotNull(it.currentYearAvg, it.historicalAvg, it.climatologyAvg) 
    }
    val minTemp = (allTemps.minOrNull() ?: 0f) - 5
    val maxTemp = (allTemps.maxOrNull() ?: 30f) + 5
    val tempRange = (maxTemp - minTemp).coerceAtLeast(1f)
    
    // Draw grid
    val gridColor = androidx.compose.ui.graphics.Color.Gray.copy(alpha = 0.2f)
    val gridPaint = androidx.compose.ui.graphics.Paint().apply {
        color = gridColor
        strokeWidth = 1f
    }
    
    // Horizontal grid lines
    for (i in 0..5) {
        val y = padding + (i / 5f) * chartHeight
        drawLine(gridPaint, start = androidx.compose.ui.geometry.Offset(padding, y), end = androidx.compose.ui.geometry.Offset(width - padding, y))
    }
    
    // Vertical grid lines
    for (i in 0..6) {
        val x = padding + (i / 6f) * chartWidth
        drawLine(gridPaint, start = androidx.compose.ui.geometry.Offset(x, padding), end = androidx.compose.ui.geometry.Offset(x, height - padding))
    }
    
    // Datasets
    val datasets = listOf(
        ChartDatasetCompose(points.map { it.currentYearAvg }, androidx.compose.ui.graphics.Color(0xFFE53935)),
        ChartDatasetCompose(points.map { it.historicalAvg }, androidx.compose.ui.graphics.Color(0xFF1E88E5)),
        ChartDatasetCompose(points.map { it.climatologyAvg }, androidx.compose.ui.graphics.Color(0xFF43A047))
    )
    
    datasets.forEach { dataset ->
        val path = androidx.compose.ui.graphics.Path()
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
        
        val paint = androidx.compose.ui.graphics.Paint().apply {
            color = dataset.color
            strokeWidth = 2.5f
            style = androidx.compose.ui.graphics.PaintingStyle.Stroke
        }
        drawPath(path, paint)
    }
    
    // Draw points for current year
    val pointPaint = androidx.compose.ui.graphics.Paint().apply {
        color = androidx.compose.ui.graphics.Color(0xFFE53935)
        style = androidx.compose.ui.graphics.PaintingStyle.Fill
    }
    
    points.forEachIndexed { index, point ->
        point.currentYearAvg?.let { value ->
            val x = padding + (index / (points.size - 1).toFloat()) * chartWidth
            val y = padding + chartHeight - ((value - minTemp) / tempRange) * chartHeight
            drawCircle(pointPaint, center = androidx.compose.ui.geometry.Offset(x, y), radius = 5f)
        }
    }
    
    // Y-axis labels
    val textStyle = androidx.compose.ui.text.TextStyle(
        color = androidx.compose.ui.graphics.Color.DarkGray.copy(alpha = 0.7f),
        fontSize = 20.sp
    )
    
    for (i in 0..5) {
        val temp = maxTemp - (i * tempRange / 5)
        val y = padding + (i / 5f) * chartHeight
        val text = "${temp.toInt()}°"
        drawText(
            text = androidx.compose.ui.text.AnnotatedString(text),
            offset = androidx.compose.ui.geometry.Offset(8f, y - 10f),
            style = textStyle
        )
    }
    
    // X-axis labels (dates)
    val xLabelStyle = androidx.compose.ui.text.TextStyle(
        color = androidx.compose.ui.graphics.Color.DarkGray.copy(alpha = 0.7f),
        fontSize = 20.sp
    )
    
    val step = max(1, points.size / 6)
    points.forEachIndexed { index, point ->
        if (index % step == 0 || index == points.size - 1) {
            val x = padding + (index / (points.size - 1).toFloat()) * chartWidth
            val text = formatShortDate(point.date)
            drawText(
                text = androidx.compose.ui.text.AnnotatedString(text),
                offset = androidx.compose.ui.geometry.Offset(x - 20f, height - padding + 10f),
                style = xLabelStyle
            )
        }
    }
}

data class ChartDatasetCompose(
    val values: List<Float?>,
    val color: androidx.compose.ui.graphics.Color
)