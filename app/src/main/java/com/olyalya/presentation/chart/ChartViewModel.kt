package com.olyalya.presentation.chart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olyalya.data.model.ChartRange
import com.olyalya.data.model.ChartUiState
import com.olyalya.data.model.TemperatureTrendPoint
import com.olyalya.domain.usecase.GetTemperatureTrendUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChartViewModel @Inject constructor(
    private val getTemperatureTrendUseCase: GetTemperatureTrendUseCase
) : ViewModel() {
    
    private val _chartState = MutableStateFlow<ChartUiState>(ChartUiState(emptyList()))
    val chartState = _chartState.asStateFlow()
    
    init {
        loadChartData(ChartRange.LAST_30_DAYS)
    }
    
    fun loadChartData(range: ChartRange) {
        viewModelScope.launch {
            val days = when (range) {
                ChartRange.LAST_7_DAYS -> 7
                ChartRange.LAST_30_DAYS -> 30
                ChartRange.LAST_YEAR -> 365
            }
            
            val result = getTemperatureTrendUseCase(days)
            val points = result.getOrNull()
            if (points != null) {
                _chartState.value = ChartUiState(
                    trendPoints = points,
                    selectedRange = range
                )
            }
        }
    }
}