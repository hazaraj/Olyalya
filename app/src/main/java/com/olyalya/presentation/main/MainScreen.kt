package com.olyalya.presentation.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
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

@Composable
fun MainScreen(navController: NavController) {
    val viewModel: MainViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val trendData by viewModel.trendData.collectAsState()
    val forecastState by viewModel.forecastState.collectAsState()
    val spaceWeatherState by viewModel.spaceWeatherState.collectAsState()
    val moonState by viewModel.moonState.collectAsState()
    val historyState by viewModel.historyState.collectAsState()
    val holidayState by viewModel.holidayState.collectAsState()
    val context = LocalContext.current

    val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) {
            viewModel.loadAllData(true)
        }
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val fine = context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != android.content.pm.PackageManager.PERMISSION_GRANTED &&
            coarse != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            locationPermissionLauncher.launch(arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    val isRefreshing = uiState is WeatherUiState.Loading

    val scrollState = rememberScrollState()

    // Determine if night based on current time
    val isNightTime = java.time.LocalTime.now().let { it.isAfter(java.time.LocalTime.of(20, 0)) || it.isBefore(java.time.LocalTime.of(6, 0)) }

    val state = uiState
    val backgroundCondition = when (state) {
        is WeatherUiState.Success -> state.current.weatherCondition
        is WeatherUiState.Offline -> state.cachedCurrent?.weatherCondition ?: com.olyalya.data.model.WeatherCondition.CLOUDY
        else -> com.olyalya.data.model.WeatherCondition.CLOUDY
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background
        WeatherBackground(
            condition = backgroundCondition,
            isNight = isNightTime,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp), // Space for bottom nav
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.padding(top = 16.dp))

            when (state) {
                is WeatherUiState.Loading -> {
                    LoadingContent()
                }
                is WeatherUiState.Success -> {
                    WeatherContent(
                        current = state.current,
                        historical = state.historical,
                        trendPoints = trendData.trendPoints,
                        selectedRange = trendData.selectedRange,
                        onRangeChange = viewModel::setChartRange,
                        isNight = isNightTime,
                        navController = navController,
                        forecastResult = forecastState,
                        spaceWeatherResult = spaceWeatherState,
                        moonResult = moonState,
                        historyResult = historyState,
                        holidayResult = holidayState
                    )
                }
                is WeatherUiState.Error -> {
                    ErrorContent(message = state.message, onRetry = state.retryAction)
                }
                is WeatherUiState.Offline -> {
                    WeatherContent(
                        current = state.cachedCurrent!!,
                        historical = state.cachedHistorical,
                        trendPoints = trendData.trendPoints,
                        selectedRange = trendData.selectedRange,
                        onRangeChange = viewModel::setChartRange,
                        isNight = isNightTime,
                        isOffline = true,
                        navController = navController,
                        forecastResult = forecastState,
                        spaceWeatherResult = spaceWeatherState,
                        moonResult = moonState,
                        historyResult = historyState,
                        holidayResult = holidayState
                    )
                }
            }

            Spacer(modifier = Modifier.padding(bottom = 24.dp))
        }

        // Refresh button overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            IconButton(
                onClick = { viewModel.loadAllData(true) },
                modifier = Modifier.alpha(if (isRefreshing) 0.5f else 1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Обновить",
                    tint = MaterialTheme.colorScheme.onSurface
                )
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
    navController: NavController,
    forecastResult: Result<List<ForecastEntry>>?,
    spaceWeatherResult: Result<SpaceWeatherUiState>?,
    moonResult: Result<MoonUiState>?,
    historyResult: Result<HistoryUiState>?,
    holidayResult: Result<HolidayUiState>?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Offline indicator
        if (isOffline) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Автономно",
                    style = WeatherTypography.Caption,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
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
        forecastResult?.getOrNull()?.let { forecast ->
            ForecastCard(forecast = forecast)
        }

        // Space Weather
        spaceWeatherResult?.getOrNull()?.let { spaceWeather ->
            SpaceWeatherCard(spaceWeather = spaceWeather)
        }

        // Moon Phase
        moonResult?.getOrNull()?.let { moon ->
            MoonCard(moonState = moon)
        }

        // History & Holidays
        val history = historyResult?.getOrNull()
        val holiday = holidayResult?.getOrNull()
        if (history != null || holiday != null) {
            HistoryCard(
                historyState = history,
                holidayState = holiday
            )
        }
    }
}

@Composable
fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.padding(top = 100.dp))
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.padding(top = 16.dp))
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
        Spacer(modifier = Modifier.padding(top = 100.dp))
        Text(text = "Ошибка", fontSize = 48.sp)
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Text(
            text = "Ошибка загрузки",
            style = WeatherTypography.HeadlineMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = message,
            style = WeatherTypography.BodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.padding(top = 24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(text = "Попробовать снова", style = WeatherTypography.LabelLarge)
        }
    }
}
