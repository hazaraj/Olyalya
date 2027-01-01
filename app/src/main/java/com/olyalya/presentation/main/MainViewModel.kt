package com.olyalya.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olyalya.data.model.ChartRange
import com.olyalya.data.model.ForecastEntry
import com.olyalya.data.model.HistoryUiState
import com.olyalya.data.model.HolidayUiState
import com.olyalya.data.model.MoonUiState
import com.olyalya.data.model.SpaceWeatherUiState
import com.olyalya.data.model.WeatherUiState
import com.olyalya.domain.usecase.GetCurrentWeatherUseCase
import com.olyalya.domain.usecase.GetForecastUseCase
import com.olyalya.domain.usecase.GetHistoricalWeatherUseCase
import com.olyalya.domain.usecase.GetHolidayUseCase
import com.olyalya.domain.usecase.GetHistoryUseCase
import com.olyalya.domain.usecase.GetMoonPhaseUseCase
import com.olyalya.domain.usecase.GetSpaceWeatherUseCase
import com.olyalya.domain.usecase.GetTemperatureTrendUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getCurrentWeatherUseCase: GetCurrentWeatherUseCase,
    private val getForecastUseCase: GetForecastUseCase,
    private val getHistoricalWeatherUseCase: GetHistoricalWeatherUseCase,
    private val getSpaceWeatherUseCase: GetSpaceWeatherUseCase,
    private val getMoonPhaseUseCase: GetMoonPhaseUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val getHolidayUseCase: GetHolidayUseCase,
    private val getTemperatureTrendUseCase: GetTemperatureTrendUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading())
    val uiState = _uiState.asStateFlow()
    
    private val _forecastState = MutableStateFlow<Result<List<ForecastEntry>>?>(null)
    val forecastState = _forecastState.asStateFlow()
    
    private val _spaceWeatherState = MutableStateFlow<Result<SpaceWeatherUiState>?>(null)
    val spaceWeatherState = _spaceWeatherState.asStateFlow()
    
    private val _moonState = MutableStateFlow<Result<MoonUiState>?>(null)
    val moonState = _moonState.asStateFlow()
    
    private val _historyState = MutableStateFlow<Result<HistoryUiState>?>(null)
    val historyState = _historyState.asStateFlow()
    
    private val _holidayState = MutableStateFlow<Result<HolidayUiState>?>(null)
    val holidayState = _holidayState.asStateFlow()
    
    private val _chartRange = MutableStateFlow<ChartRange>(ChartRange.LAST_30_DAYS)
    val chartRange = _chartRange.asStateFlow()
    
    private val _trendData = MutableStateFlow<ChartUiState>(ChartUiState(emptyList()))
    val trendData = _trendData.asStateFlow()
    
    init {
        loadAllData()
    }
    
    fun loadAllData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading("Загружаем данные...")
            
            // Load all data in parallel
            val currentDeferred = kotlinx.coroutines.async { getCurrentWeatherUseCase(forceRefresh) }
            val forecastDeferred = kotlinx.coroutines.async { getForecastUseCase() }
            val spaceWeatherDeferred = kotlinx.coroutines.async { getSpaceWeatherUseCase() }
            val moonDeferred = kotlinx.coroutines.async { getMoonPhaseUseCase() }
            val historyDeferred = kotlinx.coroutines.async { getHistoryUseCase() }
            val holidayDeferred = kotlinx.coroutines.async { getHolidayUseCase() }
            val historicalDeferred = kotlinx.coroutines.async { 
                getHistoricalWeatherUseCase(LocalDate.now()) 
            }
            val trendDeferred = kotlinx.coroutines.async { getTemperatureTrendUseCase(30) }
            
            val currentResult = currentDeferred.await()
            val forecastResult = forecastDeferred.await()
            val spaceWeatherResult = spaceWeatherDeferred.await()
            val moonResult = moonDeferred.await()
            val historyResult = historyDeferred.await()
            val holidayResult = holidayDeferred.await()
            val historicalResult = historicalDeferred.await()
            val trendResult = trendDeferred.await()
            
            _forecastState.value = forecastResult
            _spaceWeatherState.value = spaceWeatherResult
            _moonState.value = moonResult
            _historyState.value = historyResult
            _holidayState.value = holidayResult
            _trendData.value = ChartUiState(
                trendPoints = if (trendResult is Result.Success) trendResult.value else emptyList(),
                selectedRange = _chartRange.value
            )
            
            when {
                currentResult is Result.Success -> {
                    _uiState.value = WeatherUiState.Success(
                        current = currentResult.value,
                        historical = if (historicalResult is Result.Success) historicalResult.value else null
                    )
                }
                currentResult is Result.Failure -> {
                    val cached = getCurrentWeatherUseCase.observe().firstOrNull()
                    if (cached != null) {
                        _uiState.value = WeatherUiState.Offline(
                            cached, 
                            if (historicalResult is Result.Success) historicalResult.value else null
                        )
                    } else {
                        _uiState.value = WeatherUiState.Error(
                            message = "Ошибка загрузки: ${currentResult.exception.message}",
                            retryAction = { loadAllData(true) }
                        )
                    }
                }
            }
        }
    }
    
    fun setChartRange(range: ChartRange) {
        _chartRange.value = range
        val days = when (range) {
            ChartRange.LAST_7_DAYS -> 7
            ChartRange.LAST_30_DAYS -> 30
            ChartRange.LAST_YEAR -> 365
        }
        viewModelScope.launch {
            val result = getTemperatureTrendUseCase(days)
            if (result is Result.Success) {
                _trendData.value = ChartUiState(
                    trendPoints = result.value,
                    selectedRange = range
                )
            }
        }
    }
    
    // Helper for sealed Result class
    private inline fun <T> Result<T>.getOrNull(): T? = if (this is Result.Success) value else null
}

data class ChartUiState(
    val trendPoints: List<com.olyalya.data.model.TemperatureTrendPoint>,
    val selectedRange: ChartRange = ChartRange.LAST_30_DAYS
)