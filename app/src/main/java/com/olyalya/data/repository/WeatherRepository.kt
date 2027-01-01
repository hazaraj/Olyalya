package com.olyalya.data.repository

import com.olyalya.data.model.CurrentWeatherUi
import com.olyalya.data.model.FiftyYearChartPoint
import com.olyalya.data.model.ForecastEntry
import com.olyalya.data.model.HistoricalWeatherUi
import com.olyalya.data.model.HistoricalAnomaly
import com.olyalya.data.model.HistoryUiState
import com.olyalya.data.model.HolidayUiState
import com.olyalya.data.model.MoonUiState
import com.olyalya.data.model.SpaceWeatherUiState
import com.olyalya.data.model.TemperatureTrendPoint
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    
    // Current weather
    suspend fun getCurrentWeather(forceRefresh: Boolean = false): Result<CurrentWeatherUi>
    fun observeCurrentWeather(): Flow<CurrentWeatherUi?>
    
    // 5-day forecast
    suspend fun getForecast(): Result<List<ForecastEntry>>
    fun observeForecast(): Flow<List<ForecastEntry>?>
    
    // Space weather
    suspend fun getSpaceWeather(): Result<SpaceWeatherUiState>
    fun observeSpaceWeather(): Flow<SpaceWeatherUiState?>
    
    // Moon phase
    suspend fun getMoonPhase(): Result<MoonUiState>
    fun observeMoonPhase(): Flow<MoonUiState?>
    
    // History & Holidays
    suspend fun getHistory(): Result<HistoryUiState>
    fun observeHistory(): Flow<HistoryUiState?>
    
    suspend fun getHolidays(): Result<HolidayUiState>
    fun observeHolidays(): Flow<HolidayUiState?>
    
    // Historical weather (50 years ago)
    suspend fun getHistoricalWeather(targetDate: java.time.LocalDate): Result<HistoricalWeatherUi?>
    fun observeHistoricalWeather(date: String): Flow<HistoricalWeatherUi?>
    
    // Temperature trend (for mini chart)
    suspend fun getTemperatureTrend(days: Int): Result<List<TemperatureTrendPoint>>
    
    // 50-year chart for specific day-of-year
    suspend fun getFiftyYearChart(month: Int, dayOfMonth: Int): Result<List<FiftyYearChartPoint>>
    
    // Historical anomalies for specific date
    suspend fun getHistoricalAnomalies(targetDate: java.time.LocalDate): Result<List<HistoricalAnomaly>>
}