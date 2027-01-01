package com.olyalya.widget

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceModifier
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.spacer
import androidx.glance.text.ColorProvider
import androidx.glance.text.font.FontWeight
import androidx.glance.text.Text
import androidx.glance.unit.dp
import androidx.glance.unit.sp
import com.olyalya.data.model.CurrentWeatherUi
import com.olyalya.data.model.HistoricalWeatherUi
import com.olyalya.data.model.MoonPhaseData
import com.olyalya.data.model.SpaceWeatherUiState
import com.olyalya.data.model.StormLevel
import com.olyalya.util.TemperatureExtensions.formatTemp
import java.time.LocalDate

// Data class for widget state
data class WidgetWeatherState(
    val current: CurrentWeatherUi?,
    val historical: HistoricalWeatherUi?,
    val spaceWeather: SpaceWeatherUiState?,
    val moonPhase: MoonPhaseData?,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    val isStale: Boolean
        get() = System.currentTimeMillis() - lastUpdated > 60 * 60 * 1000 // 1 hour
}

@androidx.glance.GlanceAppWidget
class WeatherWidget : androidx.glance.GlanceAppWidget() {
    
    override fun provideGlance(context: Context, glanceId: androidx.glance.GlanceId) {
        provideContent(context, glanceId)
    }
    
    @androidx.glance.Composable
    fun provideContent(context: Context, glanceId: androidx.glance.GlanceId) {
        val state = getWidgetState(context)
        
        val primaryColor = if (state.isStale) ColorProvider(0xFF90A4AE) else ColorProvider(0xFF64B5F6)
        
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(0xFF1A1A2E)
                .padding(16.dp)
        ) {
            Column(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = androidx.glance.Alignment.Horizontal.Center
            ) {
                // Header with location and update time
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalArrangement = androidx.glance.Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "🌤 WeatherCompare",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorProvider(0xFFFFFFFF)
                        )
                        if (state.isStale) {
                            Text(
                                text = "Данные устарели",
                                fontSize = 10.sp,
                                color = ColorProvider(0xFFFF9800)
                            )
                        }
                    }
                    
                    Text(
                        text = formatLastUpdated(state.lastUpdated),
                        fontSize = 10.sp,
                        color = ColorProvider(0xFF90A4AE)
                    )
                }
                
                androidx.glance.layout.Spacer(modifier = GlanceModifier.padding(top = 12.dp))
                
                // Current weather - main display
                state.current?.let { current ->
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalArrangement = androidx.glance.Arrangement.SpaceEvenly
                    ) {
                        // Temperature
                        Column(horizontalAlignment = androidx.glance.Alignment.Horizontal.Center) {
                            Text(
                                text = formatTemp(current.temperature),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorProvider(0xFFFFFFFF)
                            )
                            Text(
                                text = current.conditionDescription,
                                fontSize = 12.sp,
                                color = ColorProvider(0xFF90A4AE)
                            )
                        }
                        
                        // Historical comparison (50 years ago)
                        state.historical?.let { historical ->
                            if (historical.hasData) {
                                val diff = current.temperature - (historical.avgTemp ?: current.temperature)
                                val diffColor = when {
                                    diff > 2 -> 0xFFF44336 // Warmer - red
                                    diff < -2 -> 0xFF1E88E5 // Cooler - blue
                                    else -> 0xFF43A047 // Similar - green
                                }
                                Column(horizontalAlignment = androidx.glance.Alignment.Horizontal.Center) {
                                    Text(
                                        text = "1975: ${formatTemp(historical.avgTemp!!)}",
                                        fontSize = 14.sp,
                                        color = ColorProvider(0xFF90A4AE)
                                    )
                                    Text(
                                        text = "${if (diff > 0) "+" else ""}${formatTemp(diff)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorProvider(diffColor)
                                    )
                                }
                            }
                        }
                    }
                }
                
                androidx.glance.layout.Spacer(modifier = GlanceModifier.padding(top = 12.dp))
                
                // Space weather + Moon phase row
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalArrangement = androidx.glance.Arrangement.SpaceEvenly
                ) {
                    // Kp Index
                    state.spaceWeather?.let { spaceWeather ->
                        Column(horizontalAlignment = androidx.glance.Alignment.Horizontal.Center) {
                            val stormLevel = spaceWeather.currentStormLevel
                            Text(
                                text = "☄️ Kp ${String.format("%.1f", spaceWeather.currentKp)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorProvider(stormLevel.color)
                            )
                            Text(
                                text = stormLevel.label,
                                fontSize = 10.sp,
                                color = ColorProvider(stormLevel.color)
                            )
                        }
                    }
                    
                    // Moon phase
                    state.moonPhase?.let { moon ->
                        Column(horizontalAlignment = androidx.glance.Alignment.Horizontal.Center) {
                            Text(
                                text = "${moon.phaseIcon} ${moon.illumination}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorProvider(0xFFFFD54F)
                            )
                            Text(
                                text = moon.phaseName,
                                fontSize = 10.sp,
                                color = ColorProvider(0xFF90A4AE)
                            )
                        }
                    }
                }
                
                androidx.glance.layout.Spacer(modifier = GlanceModifier.padding(top = 12.dp))
                
                // Action buttons
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalArrangement = androidx.glance.Arrangement.SpaceEvenly
                ) {
                    // Refresh button
                    androidx.glance.action.actionStartActivity(
                        intent = Intent(context, com.olyalya.MainActivity::class.java)
                            .putExtra("widget_refresh", true)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .padding(12.dp)
                                .background(0xFF64B5F6)
                                .size(width = 100.dp, height = 40.dp),
                            contentAlignment = androidx.glance.Alignment.Center
                        ) {
                            Text(
                                text = "🔄 Обновить",
                                fontSize = 12.sp,
                                color = ColorProvider(0xFFFFFFFF)
                            )
                        }
                    }
                    
                    // Open app button
                    androidx.glance.action.actionStartActivity(
                        intent = Intent(context, com.olyalya.MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .padding(12.dp)
                                .background(0xFF1E88E5)
                                .size(width = 100.dp, height = 40.dp),
                            contentAlignment = androidx.glance.Alignment.Center
                        ) {
                            Text(
                                text = "📱 Открыть",
                                fontSize = 12.sp,
                                color = ColorProvider(0xFFFFFFFF)
                            )
                        }
                    }
                }
            }
        }
    }
    
    private fun getWidgetState(context: Context): WidgetWeatherState {
        // Read from SharedPreferences (updated by WorkManager)
        val prefs = context.getSharedPreferences("widget_data", Context.MODE_PRIVATE)
        
        // For now, return mock data - in real implementation, parse from JSON stored by worker
        return WidgetWeatherState(
            current = null, // Will be populated from SharedPreferences
            historical = null,
            spaceWeather = null,
            moonPhase = null,
            lastUpdated = prefs.getLong("last_updated", 0)
        )
    }
    
    private fun formatLastUpdated(timestamp: Long): String {
        if (timestamp == 0L) return "Никогда"
        val diff = (System.currentTimeMillis() - timestamp) / 1000 / 60
        return when {
            diff < 1 -> "только что"
            diff < 60 -> "$diff мин назад"
            diff < 1440 -> "${diff / 60} ч назад"
            else -> "${diff / 1440} дн. назад"
        }
    }
    
    companion object {
        fun updateWidget(context: Context, state: WidgetWeatherState) {
            val prefs = context.getSharedPreferences("widget_data", Context.MODE_PRIVATE)
            prefs.edit()
                .putLong("last_updated", state.lastUpdated)
                // Store full state as JSON
                .apply()
            
            // Trigger widget update
            val intent = Intent(context, WeatherWidget::class.java)
            intent.action = androidx.glance.GlanceAppWidget.ACTION_UPDATE_ALL
            context.sendBroadcast(intent)
        }
    }
}