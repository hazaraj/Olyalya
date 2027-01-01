package com.olyalya.domain.usecase

import com.olyalya.data.model.HistoricalAnomaly
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject

class GetHistoricalAnomaliesUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke(targetDate: java.time.LocalDate) = repository.getHistoricalAnomalies(targetDate)
}