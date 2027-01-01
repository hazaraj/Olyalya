package com.olyalya.domain.usecase

import com.olyalya.data.model.CurrentWeatherUi
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetCurrentWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke(forceRefresh: Boolean = false) = repository.getCurrentWeather(forceRefresh)
    
    fun observe(): Flow<CurrentWeatherUi?> = repository.observeCurrentWeather()
}