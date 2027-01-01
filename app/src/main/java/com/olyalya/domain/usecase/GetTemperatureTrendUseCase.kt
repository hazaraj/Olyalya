package com.olyalya.domain.usecase

import com.olyalya.data.model.TemperatureTrendPoint
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject

class GetTemperatureTrendUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke(days: Int = 30) = repository.getTemperatureTrend(days)
}