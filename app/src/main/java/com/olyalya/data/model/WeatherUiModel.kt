package com.olyalya.data.model

import java.time.LocalDate

// UI Models for presentation layer
sealed interface WeatherUiState {
    data class Loading(val message: String = "Загрузка...") : WeatherUiState
    data class Success(val current: CurrentWeatherUi, val historical: HistoricalWeatherUi?) : WeatherUiState
    data class Error(val message: String, val retryAction: () -> Unit) : WeatherUiState
    data class Offline(val cachedCurrent: CurrentWeatherUi?, val cachedHistorical: HistoricalWeatherUi?) : WeatherUiState
}

data class CurrentWeatherUi(
    val cityName: String,
    val temperature: Double,
    val feelsLike: Double,
    val condition: String,
    val conditionDescription: String,
    val iconCode: String,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val sunrise: Long,
    val sunset: Long,
    val lastUpdated: Long
) {
    val iconUrl: String = "${com.olyalya.data.api.ApiConstants.ICON_BASE_URL}${iconCode}@2x.png"
    
    val weatherCondition: WeatherCondition
        get() = when (condition.lowercase()) {
            "clear" -> WeatherCondition.SUNNY
            "clouds" -> WeatherCondition.CLOUDY
            "rain", "drizzle", "thunderstorm" -> WeatherCondition.RAINY
            "snow" -> WeatherCondition.SNOWY
            "mist", "fog", "haze" -> WeatherCondition.CLOUDY
            else -> WeatherCondition.CLOUDY
        }
}

data class HistoricalWeatherUi(
    val date: LocalDate,
    val avgTemp: Double?,
    val minTemp: Double?,
    val maxTemp: Double?,
    val precipitation: Double?,
    val windSpeed: Double?,
    val pressure: Double?
) {
    val hasData: Boolean
        get() = avgTemp != null
}

enum class WeatherCondition {
    SUNNY, CLOUDY, RAINY, SNOWY
}

data class TemperatureTrendPoint(
    val date: LocalDate,
    val currentYearAvg: Double?,
    val historicalAvg: Double?,
    val climatologyAvg: Double?
)

data class ChartUiState(
    val trendPoints: List<TemperatureTrendPoint>,
    val selectedRange: ChartRange = ChartRange.LAST_30_DAYS
)

enum class ChartRange {
    LAST_7_DAYS("7 дней"),
    LAST_30_DAYS("30 дней"),
    LAST_YEAR("Год")
    
    private val displayName: String
    override fun toString(): String = displayName
}