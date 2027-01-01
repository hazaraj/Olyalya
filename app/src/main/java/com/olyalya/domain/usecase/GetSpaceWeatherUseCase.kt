package com.olyalya.domain.usecase

import com.olyalya.data.model.SpaceWeatherUiState
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetSpaceWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke() = repository.getSpaceWeather()
    
    fun observe(): Flow<SpaceWeatherUiState?> = repository.observeSpaceWeather()
}