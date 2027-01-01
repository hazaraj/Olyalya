package com.olyalya.domain.usecase

import com.olyalya.data.model.FiftyYearChartPoint
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject

class GetFiftyYearChartUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke(month: Int, dayOfMonth: Int) = repository.getFiftyYearChart(month, dayOfMonth)
}