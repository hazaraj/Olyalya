package com.olyalya.data.model

import com.squareup.moshi.Json
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset

// NOAA отдаёт то "2026-12-25T00:00:00", то "...Z"/"+00:00", то "2026-12-25 00:00"
internal fun parseNoaaDateTime(raw: String): OffsetDateTime {
    val s = raw.trim().replace(" ", "T")
    return try {
        OffsetDateTime.parse(s)
    } catch (e: Exception) {
        try {
            LocalDateTime.parse(s).atOffset(ZoneOffset.UTC)
        } catch (e: Exception) {
            try {
                LocalDateTime.parse(s.substringBefore('.').let { if (it.length == 16) "$it:00" else it }).atOffset(ZoneOffset.UTC)
            } catch (e: Exception) {
                OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC)
            }
        }
    }
}

// Kp Index Observed (last ~7 days)
typealias KpIndexResponse = List<KpIndexEntry>

data class KpIndexEntry(
    @Json(name = "time_tag") val timeTag: String,
    @Json(name = "Kp") val kp: Double,
    @Json(name = "a_running") val aRunning: Int?,
    @Json(name = "station_count") val stationCount: Int?
) {
    val dateTime: java.time.OffsetDateTime = parseNoaaDateTime(timeTag)
    val date: java.time.LocalDate = dateTime.toLocalDate()
    val hour: Int = dateTime.hour
    
    val stormLevel: StormLevel
        get() = when {
            kp >= 9 -> StormLevel.G5
            kp >= 8 -> StormLevel.G4
            kp >= 7 -> StormLevel.G3
            kp >= 6 -> StormLevel.G2
            kp >= 5 -> StormLevel.G1
            else -> StormLevel.QUIET
        }
}

// Kp Index Forecast (3 days: observed/estimated/predicted)
typealias KpForecastResponse = List<KpForecastEntry>

data class KpForecastEntry(
    @Json(name = "time_tag") val timeTag: String,
    @Json(name = "kp") val kp: Double,
    @Json(name = "observed") val observed: String, // "observed", "estimated", "predicted"
    @Json(name = "noaa_scale") val noaaScale: String? // "G1", "G2", etc.
) {
    val dateTime: java.time.OffsetDateTime = parseNoaaDateTime(timeTag)
    val date: java.time.LocalDate = dateTime.toLocalDate()
    val hour: Int = dateTime.hour
    val isForecast: Boolean = observed != "observed"
    
    val stormLevel: StormLevel
        get() = when {
            kp >= 9 -> StormLevel.G5
            kp >= 8 -> StormLevel.G4
            kp >= 7 -> StormLevel.G3
            kp >= 6 -> StormLevel.G2
            kp >= 5 -> StormLevel.G1
            else -> StormLevel.QUIET
        }
}

// Space Weather Alerts
typealias SpaceWeatherAlertResponse = List<SpaceWeatherAlert>

data class SpaceWeatherAlert(
    @Json(name = "product_id") val productId: String,
    @Json(name = "issue_datetime") val issueDatetime: String,
    @Json(name = "message") val message: String
) {
    val issuedAt: java.time.OffsetDateTime = try {
        parseNoaaDateTime(issueDatetime)
    } catch (e: Exception) {
        java.time.OffsetDateTime.now()
    }
    
    val alertType: AlertType
        get() = when (productId) {
            "K04W", "K05W", "K06W", "K07W", "K08W", "K09W" -> AlertType.GEOMAGNETIC_WARNING
            "K04A", "K05A", "K06A", "K07A", "K08A", "K09A" -> AlertType.GEOMAGNETIC_ALERT
            "A20F" -> AlertType.GEOMAGNETIC_WATCH
            "TIIA", "TIVA" -> AlertType.RADIO_EMISSION
            "EF3A" -> AlertType.ELECTRON_FLUX
            "PROA", "PROW" -> AlertType.PROTON_FLUX
            "XRAA", "XRAW" -> AlertType.XRAY_FLARE
            else -> AlertType.OTHER
        }
    
    val severity: AlertSeverity
        get() = when {
            productId.startsWith("K09") || productId.startsWith("K08") || productId.startsWith("K07") -> AlertSeverity.HIGH
            productId.startsWith("K06") || productId.startsWith("K05") -> AlertSeverity.MEDIUM
            productId.startsWith("K04") -> AlertSeverity.LOW
            productId == "A20F" -> AlertSeverity.MEDIUM
            else -> AlertSeverity.INFO
        }
    
    val kpLevel: Int? = extractKpLevel()
    val noaaScale: String? = extractNoaaScale()
    
    private fun extractKpLevel(): Int? {
        val patterns = listOf(
            "K-index of (\\d+)".toRegex(),
            "K=(\\d+)".toRegex(),
            "Kp (\\d+)".toRegex()
        )
        for (pattern in patterns) {
            val match = pattern.find(message)
            if (match != null) return match.groupValues[1].toIntOrNull()
        }
        return null
    }
    
    private fun extractNoaaScale(): String? {
        val pattern = "G(\\d)".toRegex()
        val match = pattern.find(message)
        return match?.groupValues?.get(1)?.let { "G$it" }
    }
}

enum class StormLevel(val label: String, val color: androidx.compose.ui.graphics.Color, val description: String) {
    QUIET("Спокойно", androidx.compose.ui.graphics.Color(0xFF43A047), "Магнитное поле спокойно"),
    G1("G1 — Слабая", androidx.compose.ui.graphics.Color(0xFF8BC34A), "Слабая геомагнитная буря"),
    G2("G2 — Умеренная", androidx.compose.ui.graphics.Color(0xFFFFC107), "Умеренная геомагнитная буря"),
    G3("G3 — Сильная", androidx.compose.ui.graphics.Color(0xFFFF9800), "Сильная геомагнитная буря"),
    G4("G4 — Очень сильная", androidx.compose.ui.graphics.Color(0xFFFF5722), "Очень сильная геомагнитная буря"),
    G5("G5 — Экстремальная", androidx.compose.ui.graphics.Color(0xFFF44336), "Экстремальная геомагнитная буря")
}

enum class AlertType {
    GEOMAGNETIC_WARNING, // Warning: expected
    GEOMAGNETIC_ALERT,   // Alert: threshold reached
    GEOMAGNETIC_WATCH,   // Watch: predicted
    RADIO_EMISSION,      // Type II/IV radio emission
    ELECTRON_FLUX,       // High electron flux
    PROTON_FLUX,         // High proton flux
    XRAY_FLARE,          // X-ray flare
    OTHER
}

enum class AlertSeverity {
    HIGH, MEDIUM, LOW, INFO
}

// Solar Wind (if available)
data class SolarWindData(
    val speed: Double?, // km/s
    val density: Double?, // protons/cm³
    val temperature: Double?, // K
    val bz: Double?, // nT (southward negative = storm risk)
    val bt: Double? // nT total field
)

// Moon Phase
data class MoonPhaseData(
    val phase: Double, // 0.0 - 1.0 (0=new, 0.5=full)
    val illumination: Int, // 0-100%
    val moonrise: String?, // ISO time
    val moonset: String?, // ISO time
    val phaseName: String
) {
    val phaseIcon: String
        get() = when {
            phase < 0.03 || phase > 0.97 -> "🌑" // New
            phase < 0.22 -> "🌒" // Waxing Crescent
            phase < 0.28 -> "🌓" // First Quarter
            phase < 0.47 -> "🌔" // Waxing Gibbous
            phase < 0.53 -> "🌕" // Full
            phase < 0.72 -> "🌖" // Waning Gibbous
            phase < 0.78 -> "🌗" // Last Quarter
            phase < 0.97 -> "🌘" // Waning Crescent
            else -> "🌑"
        }
}

// 5-Day Forecast from OpenWeatherMap
data class ForecastResponse(
    val cod: String,
    val message: Int,
    val cnt: Int,
    val list: List<ForecastEntry>,
    val city: ForecastCity
)

data class ForecastEntry(
    val dt: Long,
    val main: ForecastMain,
    val weather: List<Weather>,
    val clouds: Clouds,
    val wind: Wind,
    val visibility: Int?,
    val pop: Double, // Probability of precipitation
    val dt_txt: String
) {
    val dateTime: java.time.LocalDateTime = java.time.LocalDateTime.ofEpochSecond(dt, 0, java.time.ZoneOffset.UTC)
    val date: java.time.LocalDate = dateTime.toLocalDate()
    val hour: Int = dateTime.hour
}

data class ForecastMain(
    val temp: Double,
    val feels_like: Double,
    val temp_min: Double,
    val temp_max: Double,
    val pressure: Int,
    val humidity: Int
)

data class ForecastCity(
    val id: Int,
    val name: String,
    val coord: Coord,
    val country: String,
    val population: Int,
    val timezone: Int,
    val sunrise: Int,
    val sunset: Int
)

// UI Models for Space Weather
data class SpaceWeatherUiState(
    val currentKp: Double,
    val currentStormLevel: StormLevel,
    val kpHistory: List<KpIndexEntry>, // Last 7 days
    val kpForecast: List<KpForecastEntry>, // Next 3 days
    val activeAlerts: List<SpaceWeatherAlert>,
    val solarWind: SolarWindData?
)

data class MoonUiState(
    val currentPhase: MoonPhaseData,
    val next7Days: List<MoonPhaseData>
)

// Historical anomaly
data class HistoricalAnomaly(
    val year: Int,
    val date: java.time.LocalDate,
    val anomalyType: AnomalyType,
    val description: String,
    val value: Double,
    val mean: Double,
    val stdDev: Double
)

enum class AnomalyType {
    EXTREME_HEAT,      // Temperature > mean + 2σ
    EXTREME_COLD,      // Temperature < mean - 2σ
    HEAVY_PRECIP,      // Precipitation > mean + 2σ
    MAGNETIC_STORM,    // Kp >= 7 (G3+)
    SOLAR_FLARE,       // X-class flare
    RECORD_HIGH,       // All-time record
    RECORD_LOW         // All-time record
}

// 50-year chart data point for specific day-of-year
data class FiftyYearChartPoint(
    val year: Int,
    val avgTemp: Double?,
    val minTemp: Double?,
    val maxTemp: Double?,
    val precipitation: Double?,
    val kpIndex: Double?, // If available
    val hasAnomaly: Boolean = false,
    val anomalyType: AnomalyType? = null
)