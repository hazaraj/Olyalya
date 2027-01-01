package com.olyalya.presentation.chart

import androidx.compose.animation.core.animateFloatAsState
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
import com.olyalya.data.model.ChartRange
import com.olyalya.data.model.TemperatureTrendPoint
import com.olyalya.presentation.chart.TemperatureChart
import com.olyalya.presentation.theme.WeatherTypography
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ChartScreen() {
    val viewModel: ChartViewModel = hiltViewModel()
    val chartState by viewModel.chartState.collectAsState()
    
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
                text = "График температур",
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
                // Range selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ChartRange.values().forEach { range ->
                        val isSelected = range == chartState.selectedRange
                        androidx.compose.material3.TextButton(
                            onClick = { viewModel.loadChartData(range) },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                contentColor = if (isSelected) 
                                    androidx.compose.material3.MaterialTheme.colorScheme.onPrimary 
                                    else androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                containerColor = if (isSelected) 
                                    androidx.compose.material3.MaterialTheme.colorScheme.primary 
                                    else Color.Transparent
                            )
                        ) {
                            Text(text = range.toString(), style = WeatherTypography.LabelLarge)
                        }
                    }
                }
                
                // Full-screen chart
                TemperatureChart(
                    trendPoints = chartState.trendPoints,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                
                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = Color(0xFFE53935), label = "Текущий год")
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 24.dp))
                    LegendItem(color = Color(0xFF1E88E5), label = "1975 год")
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 24.dp))
                    LegendItem(color = Color(0xFF43A047), label = "Климат. норма")
                }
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
        Text(
            text = label, 
            style = WeatherTypography.Caption, 
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}