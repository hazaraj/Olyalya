package com.olyalya.presentation.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PullRefreshContainer
import androidx.compose.material3.PullRefreshIndicator
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.olyalya.data.model.ChartRange
import com.olyalya.data.model.ForecastEntry
import com.olyalya.data.model.HistoryUiState
import com.olyalya.data.model.HolidayUiState
import com.olyalya.data.model.MoonUiState
import com.olyalya.data.model.SpaceWeatherUiState
import com.olyalya.data.model.WeatherUiState
import com.olyalya.presentation.main.components.CurrentWeatherCard
import com.olyalya.presentation.main.components.ForecastCard
import com.olyalya.presentation.main.components.HistoryCard
import com.olyalya.presentation.main.components.HistoricalComparisonCard
import com.olyalya.presentation.main.components.MoonCard
import com.olyalya.presentation.main.components.SpaceWeatherCard
import com.olyalya.presentation.main.components.TemperatureTrendChart
import com.olyalya.presentation.main.components.WeatherBackground
import com.olyalya.presentation.theme.WeatherTypography
import com.olyalya.util.DateExtensions.isNight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavController
import androidx.navigation.compose.rememberNavController

@Composable
fun MainScreen(navController: NavController) {
    val viewModel: MainViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val trendData by viewModel.trendData.collectAsStateWithLifecycle()
    val forecastState by viewModel.forecastState.collectAsStateWithLifecycle()
    val spaceWeatherState by viewModel.spaceWeatherState.collectAsStateWithLifecycle()
    val moonState by viewModel.moonState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val holidayState by viewModel.holidayState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    var pullRefreshState by remember { mutableStateOf(PullRefreshContainer.PullRefreshState.Idle) }
    val isRefreshing = pullRefreshState == PullRefreshContainer.PullRefreshState.Loading
    
    val scrollState = rememberScrollState()
    
    // Determine if night based on current time
    val isNightTime = java.time.LocalTime.now().let { it.isAfter(java.time.LocalTime.of(20, 0)) || it.isBefore(java.time.LocalTime.of(6, 0)) }
    
    val backgroundCondition = when (uiState) {
        is WeatherUiState.Success -> uiState.current.weatherCondition
        is WeatherUiState.Offline -> uiState.cachedCurrent?.weatherCondition ?: com.olyalya.data.model.WeatherCondition.CLOUDY
        else -> com.olyalya.data.model.WeatherCondition.CLOUDY
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Background
        WeatherBackground(
            condition = backgroundCondition,
            isNight = isNightTime,
            modifier = Modifier.fillMaxSize()
        )
        
        // Content with pull-to-refresh
        PullRefreshContainer(
            refreshing = isRefreshing,
            state = pullRefreshState,
            onRefresh = { viewModel.loadData(true); pullRefreshState = PullRefreshContainer.PullRefreshState.Idle }
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(bottom = 100.dp), // Space for bottom nav
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
                
                when (uiState) {
                    is WeatherUiState.Loading -> {
                        LoadingContent()
                    }
                    is WeatherUiState.Success -> {
                        WeatherContent(
                            current = uiState.current,
                            historical = uiState.historical,
                            trendPoints = trendData.trendPoints,
                            selectedRange = trendData.selectedRange,
                            onRangeChange = viewModel::setChartRange,
                            isNight = isNightTime,
                            forecastResult = forecastState,
                            spaceWeatherResult = spaceWeatherState,
                            moonResult = moonState,
                            historyResult = historyState,
                            holidayResult = holidayState
                        )
                    }
                    is WeatherUiState.Error -> {
                        ErrorContent(message = uiState.message, onRetry = uiState.retryAction)
                    }
                    is WeatherUiState.Offline -> {
                        WeatherContent(
                            current = uiState.cachedCurrent!!,
                            historical = uiState.cachedHistorical,
                            trendPoints = trendData.trendPoints,
                            selectedRange = trendData.selectedRange,
                            onRangeChange = viewModel::setChartRange,
                            isNight = isNightTime,
                            isOffline = true,
                            forecastResult = forecastState,
                            spaceWeatherResult = spaceWeatherState,
                            moonResult = moonState,
                            historyResult = historyState,
                            holidayResult = holidayState
                        )
                    }
                }
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(bottom = 24.dp))
            }
        }
        
        // Pull refresh indicator
        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        
        // Refresh button overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            IconButton(
                onClick = { viewModel.loadData(true) },
                modifier = Modifier.alpha(if (isRefreshing) 0.5f else 1f)
            ) {
                androidx.compose.material.icons.filled.Refresh()
            }
        }
    }
}

@Composable
fun WeatherContent(
    current: com.olyalya.data.model.CurrentWeatherUi,
    historical: com.olyalya.data.model.HistoricalWeatherUi?,
    trendPoints: List<com.olyalya.data.model.TemperatureTrendPoint>,
    selectedRange: ChartRange,
    onRangeChange: (ChartRange) -> Unit,
    isNight: Boolean,
    isOffline: Boolean = false,
    forecastResult: androidx.compose.runtime.State<Result<List<ForecastEntry>>?>,
    spaceWeatherResult: androidx.compose.runtime.State<Result<SpaceWeatherUiState>?>,
    moonResult: androidx.compose.runtime.State<Result<MoonUiState>?>,
    historyResult: androidx.compose.runtime.State<Result<HistoryUiState>?>,
    holidayResult: androidx.compose.runtime.State<Result<HolidayUiState>?>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Offline indicator
        if (isOffline) {
            androidx.compose.material3.Badge(
                badgeContent = { Text(text = "Автономно", style = WeatherTypography.Caption) },
                backgroundColor = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Text(text = "", modifier = Modifier.size(0.dp))
            }
        }
        
        // Current weather card
        CurrentWeatherCard(weather = current)
        
        // Historical comparison
        HistoricalComparisonCard(
            currentWeather = current,
            historicalWeather = historical,
            navController = navController
        )
        
        // Temperature trend chart
        TemperatureTrendChart(
            trendPoints = trendPoints,
            selectedRange = selectedRange,
            onRangeChange = onRangeChange,
            currentCondition = current.weatherCondition
        )
        
        // 5-Day Forecast
        forecastResult.value?.let { result ->
            if (result is Result.Success) {
                ForecastCard(forecast = result.value)
            }
        }
        
        // Space Weather
        spaceWeatherResult.value?.let { result ->
            if (result is Result.Success) {
                SpaceWeatherCard(spaceWeather = result.value)
            }
        }
        
        // Moon Phase
        moonResult.value?.let { result ->
            if (result is Result.Success) {
                MoonCard(moonState = result.value)
            }
        }
        
        // History & Holidays
        historyResult.value?.let { hResult ->
            holidayResult.value?.let { holResult ->
                if (hResult is Result.Success || holResult is Result.Success) {
                    HistoryCard(
                        historyState = if (hResult is Result.Success) hResult.value else null,
                        holidayState = if (holResult is Result.Success) holResult.value else null
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 100.dp))
        androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = MaterialTheme.colorScheme.primary
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
        Text(
            text = "Загружаем погоду...",
            style = WeatherTypography.BodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 100.dp))
        Text(text = "⚠️", fontSize = 48.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
        Text(
            text = "Ошибка загрузки",
            style = WeatherTypography.HeadlineMedium,
            color = MaterialTheme.colorScheme.error
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = message,
            style = WeatherTypography.BodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = androidx.compose.ui.text.TextAlign.Center
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 24.dp))
        androidx.compose.material3.Button(
            onClick = onRetry,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(text = "Попробовать снова", style = WeatherTypography.LabelLarge)
        }
    }
}