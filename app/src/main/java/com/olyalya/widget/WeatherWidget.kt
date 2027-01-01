package com.olyalya.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceComposable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.olyalya.MainActivity
import kotlin.math.roundToInt

private const val PREFS_NAME = "widget_data"
private const val STALE_AFTER_MS = 60 * 60 * 1000L

/** Flat snapshot of what the widget shows, persisted between worker runs. */
data class WidgetWeatherState(
    val temperature: Int? = null,
    val conditionDescription: String = "",
    val diffFrom1975: Double? = null,
    val kp: Double = 0.0,
    val stormLabel: String = "—",
    val stormColor: Int = 0xFF43A047.toInt(),
    val moonIcon: String = "",
    val moonPhaseName: String = "",
    val illumination: Int = 0,
    val lastUpdated: Long = 0L
) {
    val isStale: Boolean
        get() = lastUpdated == 0L || System.currentTimeMillis() - lastUpdated > STALE_AFTER_MS

    companion object {
        fun save(context: Context, state: WidgetWeatherState) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putInt("temperature", state.temperature ?: -999)
                .putString("condition", state.conditionDescription)
                .putString("diff", state.diffFrom1975?.toString())
                .putString("kp", state.kp.toString())
                .putString("storm_label", state.stormLabel)
                .putInt("storm_color", state.stormColor)
                .putString("moon_icon", state.moonIcon)
                .putString("moon_name", state.moonPhaseName)
                .putInt("illumination", state.illumination)
                .putLong("last_updated", state.lastUpdated)
                .apply()
        }

        fun load(context: Context): WidgetWeatherState {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val storedTemp = prefs.getInt("temperature", -999)
            return WidgetWeatherState(
                temperature = storedTemp.takeUnless { it == -999 },
                conditionDescription = prefs.getString("condition", "").orEmpty(),
                diffFrom1975 = prefs.getString("diff", null)?.toDoubleOrNull(),
                kp = prefs.getString("kp", null)?.toDoubleOrNull() ?: 0.0,
                stormLabel = prefs.getString("storm_label", "—").orEmpty(),
                stormColor = prefs.getInt("storm_color", 0xFF43A047.toInt()),
                moonIcon = prefs.getString("moon_icon", "").orEmpty(),
                moonPhaseName = prefs.getString("moon_name", "").orEmpty(),
                illumination = prefs.getInt("illumination", 0),
                lastUpdated = prefs.getLong("last_updated", 0L)
            )
        }
    }
}

class WeatherWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = WidgetWeatherState.load(context)
        provideContent { Content(context, state) }
    }

    @Composable
    @GlanceComposable
    private fun Content(context: Context, state: WidgetWeatherState) {
        val dimColor = colorProvider(0xFF90A4AE.toInt())
        val brightColor = colorProvider(0xFFFFFFFF.toInt())
        val accentColor = colorProvider(if (state.isStale) 0xFF607D8B.toInt() else 0xFF64B5F6.toInt())

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colorProvider(0xFF1A1A2E.toInt()))
                .padding(16.dp)
        ) {
            Column(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = "🌤 Olyalya",
                        style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = brightColor)
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = if (state.isStale) "Данные устарели" else formatLastUpdated(state.lastUpdated),
                        style = TextStyle(
                            fontSize = 10.sp,
                            color = if (state.isStale) colorProvider(0xFFFF9800.toInt()) else dimColor
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.height(12.dp))

                if (state.temperature != null) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                            Text(
                                text = "${state.temperature}°",
                                style = TextStyle(
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = brightColor
                                )
                            )
                            Text(
                                text = state.conditionDescription,
                                style = TextStyle(fontSize = 12.sp, color = dimColor)
                            )
                        }
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        state.diffFrom1975?.let { diff ->
                            Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                                Text(
                                    text = "1975: ${formatDiff(-diff)}",
                                    style = TextStyle(fontSize = 14.sp, color = dimColor)
                                )
                                Text(
                                    text = formatDiff(diff),
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorProvider(diffColor(diff))
                                    )
                                )
                            }
                        }
                        Spacer(modifier = GlanceModifier.defaultWeight())
                    }
                } else {
                    Text(
                        text = "Нет данных о погоде",
                        style = TextStyle(fontSize = 14.sp, color = dimColor)
                    )
                }

                Spacer(modifier = GlanceModifier.height(12.dp))

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                        Text(
                            text = "☄️ Kp ${String.format("%.1f", state.kp)}",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorProvider(state.stormColor)
                            )
                        )
                        Text(
                            text = state.stormLabel,
                            style = TextStyle(fontSize = 10.sp, color = colorProvider(state.stormColor))
                        )
                    }
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                        Text(
                            text = "${state.moonIcon} ${state.illumination}%",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorProvider(0xFFFFD547.toInt())
                            )
                        )
                        Text(
                            text = state.moonPhaseName,
                            style = TextStyle(fontSize = 10.sp, color = dimColor)
                        )
                    }
                    Spacer(modifier = GlanceModifier.defaultWeight())
                }

                Spacer(modifier = GlanceModifier.height(12.dp))

                Row(
                    modifier = GlanceModifier.fillMaxWidth()
                ) {
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Button(
                        label = "🔄 Обновить",
                        background = accentColor,
                        modifier = GlanceModifier.clickable(startApp(context, refresh = true))
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Button(
                        label = "📱 Открыть",
                        background = colorProvider(0xFF1E88E5.toInt()),
                        modifier = GlanceModifier.clickable(startApp(context, refresh = false))
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                }
            }
        }
    }

    @Composable
    @GlanceComposable
    private fun Button(label: String, background: ColorProvider, modifier: GlanceModifier) {
        Box(
            modifier = modifier
                .background(background)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorProvider(0xFF0D0D1A.toInt())
                )
            )
        }
    }

    private fun startApp(context: Context, refresh: Boolean) = actionStartActivity(
        Intent(context, MainActivity::class.java)
            .setAction(if (refresh) ACTION_REFRESH else ACTION_OPEN)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )

    private fun formatLastUpdated(timestamp: Long): String {
        if (timestamp == 0L) return "Никогда"
        val minutes = (System.currentTimeMillis() - timestamp) / 1000 / 60
        return when {
            minutes < 1 -> "только что"
            minutes < 60 -> "$minutes мин назад"
            minutes < 1440 -> "${minutes / 60} ч назад"
            else -> "${minutes / 1440} дн. назад"
        }
    }

    private fun formatDiff(diff: Double): String {
        val value = diff.roundToInt()
        return if (value > 0) "+$value°" else "$value°"
    }

    private fun diffColor(diff: Double): Int = when {
        diff > 2 -> 0xFFF44336.toInt()
        diff < -2 -> 0xFF1E88E5.toInt()
        else -> 0xFF43A047.toInt()
    }

    companion object {
        const val ACTION_OPEN = "com.olyalya.widget.OPEN"
        const val ACTION_REFRESH = "com.olyalya.widget.REFRESH"
    }
}

private fun colorProvider(color: Int): ColorProvider = object : ColorProvider {
    override fun getColor(context: Context): Color = Color(color)
}
