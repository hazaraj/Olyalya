package com.olyalya.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.compose.ui.graphics.toArgb
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.olyalya.domain.usecase.GetCurrentWeatherUseCase
import com.olyalya.domain.usecase.GetHistoricalWeatherUseCase
import com.olyalya.domain.usecase.GetMoonPhaseUseCase
import com.olyalya.domain.usecase.GetSpaceWeatherUseCase
import java.time.LocalDate
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlin.math.roundToInt

@HiltWorker
class WidgetUpdateWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val getCurrentWeatherUseCase: GetCurrentWeatherUseCase,
    private val getHistoricalWeatherUseCase: GetHistoricalWeatherUseCase,
    private val getSpaceWeatherUseCase: GetSpaceWeatherUseCase,
    private val getMoonPhaseUseCase: GetMoonPhaseUseCase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val current = getCurrentWeatherUseCase(forceRefresh = true).getOrNull()
        val historical = getHistoricalWeatherUseCase(LocalDate.now()).getOrNull()
        val spaceWeather = getSpaceWeatherUseCase().getOrNull()
        val moon = getMoonPhaseUseCase().getOrNull()?.currentPhase

        WidgetWeatherState(
            temperature = current?.temperature?.roundToInt(),
            conditionDescription = current?.conditionDescription.orEmpty(),
            diffFrom1975 = current?.temperature?.let { temp -> historical?.avgTemp?.let { temp - it } },
            kp = spaceWeather?.currentKp ?: 0.0,
            stormLabel = spaceWeather?.currentStormLevel?.label ?: "—",
            stormColor = spaceWeather?.currentStormLevel?.color?.toArgb() ?: 0xFF43A047.toInt(),
            moonIcon = moon?.phaseIcon.orEmpty(),
            moonPhaseName = moon?.phaseName.orEmpty(),
            illumination = moon?.illumination ?: 0,
            lastUpdated = System.currentTimeMillis()
        ).let { WidgetWeatherState.save(applicationContext, it) }

        WeatherWidget().updateAll(applicationContext)
        return Result.success()
    }
}
