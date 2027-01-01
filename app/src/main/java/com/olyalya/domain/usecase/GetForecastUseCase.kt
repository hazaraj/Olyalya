package com.olyalya.domain.usecase

import com.olyalya.data.model.ForecastEntry
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetForecastUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke() = repository.getForecast()
    
    fun observe(): Flow<List<ForecastEntry>?> = repository.observeForecast()
}