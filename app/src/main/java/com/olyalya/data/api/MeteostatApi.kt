package com.olyalya.data.api

import com.olyalya.data.model.HistoricalWeatherResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface MeteostatApi {
    
    @GET("stations/daily")
    suspend fun getHistoricalDaily(
        @Header("X-RapidAPI-Key") apiKey: String,
        @Header("X-RapidAPI-Host") host: String,
        @Query("station") station: String,
        @Query("start") start: String,
        @Query("end") end: String
    ): HistoricalWeatherResponse
}