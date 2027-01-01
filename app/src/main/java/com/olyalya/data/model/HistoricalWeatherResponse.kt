package com.olyalya.data.model

import com.squareup.moshi.Json

data class HistoricalWeatherResponse(
    @Json(name = "data") val data: List<HistoricalDayData>?,
    @Json(name = "meta") val meta: Meta?
)

data class HistoricalDayData(
    @Json(name = "date") val date: String,
    @Json(name = "tavg") val tavg: Double?,
    @Json(name = "tmin") val tmin: Double?,
    @Json(name = "tmax") val tmax: Double?,
    @Json(name = "prcp") val prcp: Double?,
    @Json(name = "wspd") val wspd: Double?,
    @Json(name = "pres") val pres: Double?,
    @Json(name = "tsun") val tsun: Double?
)

data class Meta(
    @Json(name = "station") val station: String,
    @Json(name = "timezone") val timezone: String
)