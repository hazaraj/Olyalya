package com.olyalya.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "current_weather")
data class CurrentWeatherEntity(
    @PrimaryKey val id: Int = 1, // Single entry for current weather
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
    val lastUpdated: Long,
    val timestamp: Long = System.currentTimeMillis()
)