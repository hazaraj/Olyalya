package com.olyalya.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "historical_weather")
data class HistoricalWeatherEntity(
    @PrimaryKey val date: String, // ISO format: yyyy-MM-dd
    val avgTemp: Double?,
    val minTemp: Double?,
    val maxTemp: Double?,
    val precipitation: Double?,
    val windSpeed: Double?,
    val pressure: Double?
) {
    val localDate: LocalDate
        get() = LocalDate.parse(date)
}