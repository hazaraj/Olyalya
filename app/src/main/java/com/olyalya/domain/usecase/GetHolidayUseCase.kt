package com.olyalya.domain.usecase

import com.olyalya.data.model.HolidayUiState
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetHolidayUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke() = repository.getHolidays()
    
    fun observe(): Flow<HolidayUiState?> = repository.observeHolidays()
}