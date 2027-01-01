package com.olyalya.util

import com.olyalya.data.model.CurrentWeatherResponse
import com.olyalya.data.model.CurrentWeatherUi
import com.olyalya.data.model.WeatherCondition
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

// Extension to convert API response to UI model
fun CurrentWeatherResponse.toUiModel(): CurrentWeatherUi {
    val weather = this.weather.firstOrNull()
    val main = this.main
    val wind = this.wind
    val sys = this.sys
    
    val condition = weather?.main?.lowercase() ?: "clear"
    val weatherCondition = when (condition) {
        "clear" -> WeatherCondition.SUNNY
        "clouds" -> WeatherCondition.CLOUDY
        "rain", "drizzle", "thunderstorm" -> WeatherCondition.RAINY
        "snow" -> WeatherCondition.SNOWY
        "mist", "fog", "haze" -> WeatherCondition.CLOUDY
        else -> WeatherCondition.CLOUDY
    }
    
    return CurrentWeatherUi(
        cityName = this.name ?: "Ростов-на-Дону",
        temperature = main.temp,
        feelsLike = main.feelsLike,
        condition = condition,
        conditionDescription = weather?.description?.capitalize() ?: "Ясно",
        iconCode = weather?.icon ?: "01d",
        humidity = main.humidity,
        pressure = main.pressure,
        windSpeed = wind?.speed ?: 0.0,
        windDirection = wind?.deg ?: 0,
        sunrise = (sys?.sunrise ?: 0) * 1000L,
        sunset = (sys?.sunset ?: 0) * 1000L,
        lastUpdated = (this.dt * 1000L)
    )
}