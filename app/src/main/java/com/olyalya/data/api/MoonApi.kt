package com.olyalya.data.api

import com.olyalya.data.model.MoonPhaseResponse
import com.olyalya.data.model.ForecastResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface MoonApi {
    
    // Open-Meteo - Moon phase, moonrise, moonset
    @GET("v1/forecast")
    suspend fun getMoonPhase(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String, // "moonrise,moonset,moon_phase"
        @Query("timezone") timezone: String,
        @Query("forecast_days") forecastDays: Int = 7
    ): MoonPhaseResponse
}

interface ForecastApi {
    
    // OpenWeatherMap 5-day/3-hour forecast
    @GET("forecast")
    suspend fun getForecast(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("units") units: String,
        @Query("lang") lang: String,
        @Query("appid") apiKey: String
    ): ForecastResponse
    
    @GET("forecast")
    suspend fun getForecastByCity(
        @Query("q") city: String,
        @Query("units") units: String,
        @Query("lang") lang: String,
        @Query("appid") apiKey: String
    ): ForecastResponse
}