package com.olyalya.domain.usecase

import com.olyalya.data.model.HistoryUiState
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetHistoryUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    
    suspend operator fun invoke() = repository.getHistory()
    
    fun observe(): Flow<HistoryUiState?> = repository.observeHistory()
}