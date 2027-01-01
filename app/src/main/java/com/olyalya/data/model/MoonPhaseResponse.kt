package com.olyalya.data.model

import com.squareup.moshi.Json

data class MoonPhaseResponse(
    val latitude: Double,
    val longitude: Double,
    val generationtime_ms: Double,
    val utc_offset_seconds: Int,
    val timezone: String,
    val timezone_abbreviation: String,
    val elevation: Double,
    val daily_units: MoonDailyUnits,
    val daily: MoonDailyData
)

data class MoonDailyUnits(
    val time: String,
    val moonrise: String,
    val moonset: String,
    val moon_phase: String
)

data class MoonDailyData(
    val time: List<String>,
    val moonrise: List<String>,
    val moonset: List<String>,
    val moon_phase: List<Double>
)