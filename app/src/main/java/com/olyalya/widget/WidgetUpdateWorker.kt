package com.olyalya.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.olyalya.data.model.CurrentWeatherUi
import com.olyalya.data.model.HistoricalWeatherUi
import com.olyalya.data.model.MoonPhaseData
import com.olyalya.data.model.SpaceWeatherUiState
import com.olyalya.domain.usecase.GetCurrentWeatherUseCase
import com.olyalya.domain.usecase.GetHistoricalWeatherUseCase
import com.olyalya.domain.usecase.GetMoonPhaseUseCase
import com.olyalya.domain.usecase.GetSpaceWeatherUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

class WidgetUpdateWorker @Inject constructor(
    context: Context,
    params: WorkerParameters,
    private val getCurrentWeatherUseCase: GetCurrentWeatherUseCase,
    private val getHistoricalWeatherUseCase: GetHistoricalWeatherUseCase,
    private val getSpaceWeatherUseCase: GetSpaceWeatherUseCase,
    private val getMoonPhaseUseCase: GetMoonPhaseUseCase
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Fetch all data in parallel
            val currentDeferred = kotlinx.coroutines.async { getCurrentWeatherUseCase(true) }
            val historicalDeferred = kotlinx.coroutines.async { getHistoricalWeatherUseCase(LocalDate.now()) }
            val spaceWeatherDeferred = kotlinx.coroutines.async { getSpaceWeatherUseCase() }
            val moonDeferred = kotlinx.coroutines.async { getMoonPhaseUseCase() }
            
            val currentResult = currentDeferred.await()
            val historicalResult = historicalDeferred.await()
            val spaceWeatherResult = spaceWeatherDeferred.await()
            val moonResult = moonDeferred.await()
            
            val widgetState = WidgetWeatherState(
                current = if (currentResult is Result.Success) currentResult.value else null,
                historical = if (historicalResult is Result.Success) historicalResult.value else null,
                spaceWeather = if (spaceWeatherResult is Result.Success) spaceWeatherResult.value else null,
                moonPhase = if (moonResult is Result.Success) moonResult.value else null,
                lastUpdated = System.currentTimeMillis()
            )
            
            // Update widget
            WeatherWidget.updateWidget(applicationContext, widgetState)
            
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}