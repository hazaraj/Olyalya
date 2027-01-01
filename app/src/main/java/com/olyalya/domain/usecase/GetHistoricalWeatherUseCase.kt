package com.olyalya.domain.usecase

import com.olyalya.data.model.HistoricalWeatherUi
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetHistoricalWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke(targetDate: java.time.LocalDate) = repository.getHistoricalWeather(targetDate)
    
    fun observe(date: String): Flow<HistoricalWeatherUi?> = repository.observeHistoricalWeather(date)
}