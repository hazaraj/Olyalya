package com.olyalya.presentation.chart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olyalya.data.model.FiftyYearChartPoint
import com.olyalya.data.model.HistoricalAnomaly
import com.olyalya.domain.usecase.GetFiftyYearChartUseCase
import com.olyalya.domain.usecase.GetHistoricalAnomaliesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class FiftyYearChartViewModel @Inject constructor(
    private val getFiftyYearChartUseCase: GetFiftyYearChartUseCase,
    private val getHistoricalAnomaliesUseCase: GetHistoricalAnomaliesUseCase
) : ViewModel() {
    
    private val _chartState = MutableStateFlow<FiftyYearChartState>(FiftyYearChartState(emptyList(), emptyList()))
    val chartState = _chartState.asStateFlow()
    
    private var currentMonth = 1
    private var currentDay = 1
    
    fun loadChart(month: Int, dayOfMonth: Int) {
        currentMonth = month
        currentDay = dayOfMonth
        viewModelScope.launch {
            val chartDeferred = kotlinx.coroutines.async { getFiftyYearChartUseCase(month, dayOfMonth) }
            val anomaliesDeferred = kotlinx.coroutines.async { getHistoricalAnomaliesUseCase(LocalDate.of(2024, month, dayOfMonth)) }
            
            val chartResult = chartDeferred.await()
            val anomaliesResult = anomaliesDeferred.await()
            
            val points = if (chartResult is Result.Success) chartResult.value else emptyList()
            val anomalies = if (anomaliesResult is Result.Success) anomaliesResult.value else emptyList()
            
            _chartState.value = FiftyYearChartState(points, anomalies)
        }
    }
}

data class FiftyYearChartState(
    val points: List<FiftyYearChartPoint>,
    val anomalies: List<HistoricalAnomaly>
)