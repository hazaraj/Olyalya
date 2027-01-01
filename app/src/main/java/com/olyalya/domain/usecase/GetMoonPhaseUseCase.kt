package com.olyalya.domain.usecase

import com.olyalya.data.model.MoonUiState
import com.olyalya.data.repository.WeatherRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetMoonPhaseUseCase @Inject constructor(
    private val repository: WeatherRepository
) {

    suspend operator fun invoke() = repository.getMoonPhase()

    fun observe(): Flow<MoonUiState?> = repository.observeMoonPhase()
}
