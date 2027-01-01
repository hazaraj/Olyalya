package com.olyalya.data.api

import com.olyalya.data.model.KpIndexResponse
import com.olyalya.data.model.SpaceWeatherAlertResponse
import com.olyalya.data.model.KpForecastResponse
import retrofit2.http.GET

interface SpaceWeatherApi {
    
    // NOAA SWPC - Planetary K-index (observed, last ~7 days)
    @GET("noaa-planetary-k-index.json")
    suspend fun getKpIndexObserved(): KpIndexResponse
    
    // NOAA SWPC - Planetary K-index Forecast (3 days: observed/estimated/predicted)
    @GET("noaa-planetary-k-index-forecast.json")
    suspend fun getKpIndexForecast(): KpForecastResponse
    
    // NOAA SWPC - Space Weather Alerts (geomagnetic storms, solar flares, etc.)
    @GET("alerts.json")
    suspend fun getSpaceWeatherAlerts(): SpaceWeatherAlertResponse
}