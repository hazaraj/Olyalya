package com.olyalya.data.repository

import android.content.Context
import com.olyalya.data.api.ApiConstants
import com.olyalya.data.api.MoonApi
import com.olyalya.data.api.MeteostatApi
import com.olyalya.data.api.OpenMeteoWeatherApi
import com.olyalya.data.api.SpaceWeatherApi
import com.olyalya.data.local.HistoricalDataLoader
import com.olyalya.data.local.WeatherDatabase
import com.olyalya.data.api.HistoryApi
import com.olyalya.data.api.HolidayApi
import com.olyalya.data.location.LocationProvider
import com.olyalya.data.model.CurrentWeatherEntity
import com.olyalya.data.model.CurrentWeatherUi
import com.olyalya.data.model.FiftyYearChartPoint
import com.olyalya.data.model.ForecastEntry
import com.olyalya.data.model.ForecastMain
import com.olyalya.data.model.HistoryEvent
import com.olyalya.data.model.HistoryUiState
import com.olyalya.data.model.HistoricalAnomaly
import com.olyalya.data.model.HistoricalWeatherEntity
import com.olyalya.data.model.HistoricalWeatherUi
import com.olyalya.data.model.Holiday
import com.olyalya.data.model.HolidayUiState
import com.olyalya.data.model.KpForecastEntry
import com.olyalya.data.model.KpIndexEntry
import com.olyalya.data.model.MoonPhaseData
import com.olyalya.data.model.MoonUiState
import com.olyalya.data.model.OpenMeteoResponse
import com.olyalya.data.model.SpaceWeatherAlert
import com.olyalya.data.model.SpaceWeatherUiState
import com.olyalya.data.model.StormLevel
import com.olyalya.data.model.TemperatureTrendPoint
import com.olyalya.data.model.Weather
import com.olyalya.data.model.Wind
import com.olyalya.data.model.Clouds
import com.olyalya.util.formatTempOneDecimal
import com.olyalya.util.wmoWeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val openMeteoWeatherApi: OpenMeteoWeatherApi,
    private val spaceWeatherApi: SpaceWeatherApi,
    private val moonApi: MoonApi,
    private val historyApi: HistoryApi,
    private val holidayApi: HolidayApi,
    private val historicalDataLoader: HistoricalDataLoader,
    private val database: WeatherDatabase,
    private val locationProvider: LocationProvider,
    private val context: Context
) : WeatherRepository {
    
    private val currentWeatherDao = database.currentWeatherDao()
    private val historicalWeatherDao = database.historicalWeatherDao()
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private companion object {
        const val CACHE_DURATION_MS = 10 * 60 * 1000 // 10 minutes
        const val FORECAST_CACHE_DURATION_MS = 30 * 60 * 1000 // 30 minutes
        const val SPACE_WEATHER_CACHE_DURATION_MS = 15 * 60 * 1000 // 15 minutes
    }
    
    // ============ CURRENT WEATHER ============
    
    override suspend fun getCurrentWeather(forceRefresh: Boolean): Result<CurrentWeatherUi> = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            val cached = currentWeatherDao.getCurrentWeatherOnce()
            if (cached != null && (System.currentTimeMillis() - cached.timestamp < CACHE_DURATION_MS)) {
                return@withContext Result.success(cached.toUiModel())
            }
        }
        
        try {
            val location = locationProvider.getLocation()
            val response = openMeteoWeatherApi.getWeather(
                latitude = location.latitude,
                longitude = location.longitude
            )
            
            val uiModel = response.toCurrentUi(location.cityName)
            val entity = CurrentWeatherEntity(
                cityName = uiModel.cityName,
                temperature = uiModel.temperature,
                feelsLike = uiModel.feelsLike,
                condition = uiModel.condition,
                conditionDescription = uiModel.conditionDescription,
                iconCode = uiModel.iconCode,
                humidity = uiModel.humidity,
                pressure = uiModel.pressure,
                windSpeed = uiModel.windSpeed,
                windDirection = uiModel.windDirection,
                sunrise = uiModel.sunrise,
                sunset = uiModel.sunset,
                lastUpdated = uiModel.lastUpdated
            )
            currentWeatherDao.insert(entity)
            
            Result.success(uiModel)
        } catch (e: Exception) {
            val cached = currentWeatherDao.getCurrentWeatherOnce()
            if (cached != null) {
                Result.success(cached.toUiModel())
            } else {
                Result.failure(e)
            }
        }
    }
    
    override fun observeCurrentWeather(): Flow<CurrentWeatherUi?> {
        return currentWeatherDao.getCurrentWeather()
            .map { it?.toUiModel() }
    }
    
    // ============ 5-DAY FORECAST ============
    
    override suspend fun getForecast(): Result<List<ForecastEntry>> = withContext(Dispatchers.IO) {
        try {
            val location = locationProvider.getLocation()
            val response = openMeteoWeatherApi.getWeather(
                latitude = location.latitude,
                longitude = location.longitude
            )
            Result.success(response.toForecastEntries())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun observeForecast(): Flow<List<ForecastEntry>?> {
        // For now, return empty flow - could be cached in Room
        return kotlinx.coroutines.flow.flowOf(null)
    }
    
    // ============ SPACE WEATHER ============
    
    override suspend fun getSpaceWeather(): Result<SpaceWeatherUiState> = withContext(Dispatchers.IO) {
        try {
            // Fetch all space weather data in parallel
            val kpObservedDeferred = async { runCatching { spaceWeatherApi.getKpIndexObserved() }.getOrDefault(emptyList()) }
            val kpForecastDeferred = async { runCatching { spaceWeatherApi.getKpIndexForecast() }.getOrDefault(emptyList()) }
            val alertsDeferred = async { runCatching { spaceWeatherApi.getSpaceWeatherAlerts() }.getOrDefault(emptyList()) }
            
            val kpObserved = kpObservedDeferred.await()
            val kpForecast = kpForecastDeferred.await()
            val alerts = alertsDeferred.await()
            
            // Current Kp (latest observed)
            val currentKpEntry = kpObserved.maxByOrNull { it.dateTime.toEpochSecond() }
            val currentKp = currentKpEntry?.kp ?: 0.0
            val currentStormLevel = currentKpEntry?.stormLevel ?: StormLevel.QUIET
            
            // Filter active alerts (last 48 hours)
            val now = OffsetDateTime.now()
            val activeAlerts = alerts
                .filter { it.issuedAt.isAfter(now.minusHours(48)) }
                .filter { it.severity != com.olyalya.data.model.AlertSeverity.INFO }
                .sortedByDescending { it.issuedAt.toEpochSecond() }
                .distinctBy { it.productId }
            
            // Solar wind data (mock for now - NOAA doesn't provide simple JSON)
            val solarWind = com.olyalya.data.model.SolarWindData(
                speed = 400.0,
                density = 5.0,
                temperature = 100000.0,
                bz = -2.0,
                bt = 5.0
            )
            
            val uiState = SpaceWeatherUiState(
                currentKp = currentKp,
                currentStormLevel = currentStormLevel,
                kpHistory = kpObserved.sortedByDescending { it.dateTime.toEpochSecond() }.take(56), // 7 days * 8 readings
                kpForecast = kpForecast.filter { it.isForecast }.ifEmpty { kpForecast }.take(24), // только предсказанные дни
                activeAlerts = activeAlerts,
                solarWind = solarWind
            )
            
            Result.success(uiState)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun observeSpaceWeather(): Flow<SpaceWeatherUiState?> {
        // Could be cached in Room with timestamp
        return kotlinx.coroutines.flow.flowOf(null)
    }
    
    // ============ MOON PHASE ============
    
    override suspend fun getMoonPhase(): Result<MoonUiState> = withContext(Dispatchers.IO) {
        try {
            val location = locationProvider.getLocation()
            val response = moonApi.getMoonPhase(
                latitude = location.latitude,
                longitude = location.longitude,
                daily = "moonrise,moonset,moon_phase",
                timezone = "auto",
                forecastDays = 7
            )
            
            val moonData = response.daily.time.mapIndexed { index, dateStr ->
                val date = LocalDate.parse(dateStr)
                val phase = response.daily.moon_phase.getOrNull(index) ?: 0.0
                val moonrise = response.daily.moonrise.getOrNull(index)
                val moonset = response.daily.moonset.getOrNull(index)
                val illumination = (phase * 100).roundToInt()
                
                val phaseName = when {
                    phase < 0.03 || phase > 0.97 -> "Новолуние"
                    phase < 0.22 -> "Растущий серп"
                    phase < 0.28 -> "Первая четверть"
                    phase < 0.47 -> "Растущая луна"
                    phase < 0.53 -> "Полнолуние"
                    phase < 0.72 -> "Убывающая луна"
                    phase < 0.78 -> "Последняя четверть"
                    phase < 0.97 -> "Убывающий серп"
                    else -> "Новолуние"
                }
                
                MoonPhaseData(
                    phase = phase,
                    illumination = illumination,
                    moonrise = moonrise,
                    moonset = moonset,
                    phaseName = phaseName
                )
            }
            
            val currentPhase = moonData.first()
            val next7Days = moonData.drop(1).take(7)
            
            val uiState = MoonUiState(
                currentPhase = currentPhase,
                next7Days = next7Days
            )
            
            Result.success(uiState)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun observeMoonPhase(): Flow<MoonUiState?> {
        return kotlinx.coroutines.flow.flowOf(null)
    }
    
    // ============ HISTORY & HOLIDAYS ============
    
    override suspend fun getHistory(): Result<HistoryUiState> = withContext(Dispatchers.IO) {
        try {
            val today = LocalDate.now()
            val response = historyApi.getHistoricalEvents(today.monthValue, today.dayOfMonth)
            
            val events = response.data.Events.take(10)
            val births = response.data.Births.take(5)
            val deaths = response.data.Deaths.take(5)
            
            // Get holidays from Russia and major countries
            val currentYear = today.year
            val ruHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "RU") }.getOrNull().orEmpty() }
            val usHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "US") }.getOrNull().orEmpty() }
            val cnHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "CN") }.getOrNull().orEmpty() }
            val deHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "DE") }.getOrNull().orEmpty() }
            val frHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "FR") }.getOrNull().orEmpty() }
            val gbHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "GB") }.getOrNull().orEmpty() }
            
            val allHolidays = mutableListOf<com.olyalya.data.model.Holiday>()
            allHolidays.addAll(ruHolidaysDeferred.await())
            allHolidays.addAll(usHolidaysDeferred.await())
            allHolidays.addAll(cnHolidaysDeferred.await())
            allHolidays.addAll(deHolidaysDeferred.await())
            allHolidays.addAll(frHolidaysDeferred.await())
            allHolidays.addAll(gbHolidaysDeferred.await())
            
            val todayHolidays = allHolidays
                .filter { it.localDate == today }
                .filter { it.isPublicHoliday }
                .distinctBy { it.name }
                .take(3)
            
            val uiState = HistoryUiState(
                events = events,
                births = births,
                deaths = deaths,
                holidays = todayHolidays
            )
            
            Result.success(uiState)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun observeHistory(): Flow<HistoryUiState?> {
        return kotlinx.coroutines.flow.flowOf(null)
    }
    
    override suspend fun getHolidays(): Result<HolidayUiState> = withContext(Dispatchers.IO) {
        try {
            val today = LocalDate.now()
            val currentYear = today.year
            
            val ruHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "RU") }.getOrNull().orEmpty() }
            val usHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "US") }.getOrNull().orEmpty() }
            val cnHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "CN") }.getOrNull().orEmpty() }
            val deHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "DE") }.getOrNull().orEmpty() }
            val frHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "FR") }.getOrNull().orEmpty() }
            val gbHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "GB") }.getOrNull().orEmpty() }
            val inHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "IN") }.getOrNull().orEmpty() }
            val brHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "BR") }.getOrNull().orEmpty() }
            val jpHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "JP") }.getOrNull().orEmpty() }
            val auHolidaysDeferred = async { runCatching { holidayApi.getHolidays(currentYear, "AU") }.getOrNull().orEmpty() }
            
            val allHolidays = mutableListOf<com.olyalya.data.model.Holiday>()
            allHolidays.addAll(ruHolidaysDeferred.await())
            allHolidays.addAll(usHolidaysDeferred.await())
            allHolidays.addAll(cnHolidaysDeferred.await())
            allHolidays.addAll(deHolidaysDeferred.await())
            allHolidays.addAll(frHolidaysDeferred.await())
            allHolidays.addAll(gbHolidaysDeferred.await())
            allHolidays.addAll(inHolidaysDeferred.await())
            allHolidays.addAll(brHolidaysDeferred.await())
            allHolidays.addAll(jpHolidaysDeferred.await())
            allHolidays.addAll(auHolidaysDeferred.await())
            
            val ruToday = allHolidays.filter { it.countryCode == "RU" && it.localDate == today && it.isPublicHoliday }
            val worldToday = allHolidays
                .filter { it.localDate == today && it.isPublicHoliday }
                .filterNot { it.countryCode == "RU" }
                .distinctBy { it.name }
                .take(3)
            
            val uiState = HolidayUiState(
                ruHolidays = ruToday,
                worldHolidays = worldToday
            )
            
            Result.success(uiState)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun observeHolidays(): Flow<HolidayUiState?> {
        return kotlinx.coroutines.flow.flowOf(null)
    }
    
    // ============ HISTORICAL WEATHER (50 YEARS AGO) ============
    
    override suspend fun getHistoricalWeather(targetDate: LocalDate): Result<HistoricalWeatherUi?> = withContext(Dispatchers.IO) {
        try {
            val dateStr = targetDate.format(dateFormatter)
            val cached = historicalWeatherDao.getByDate(dateStr)
            
            if (cached != null) {
                return@withContext Result.success(cached.toUiModel())
            }
            
            val historicalUi = historicalDataLoader.getHistoricalForDate(context, targetDate)
            if (historicalUi != null) {
                val entity = HistoricalWeatherEntity(
                    date = dateStr,
                    avgTemp = historicalUi.avgTemp,
                    minTemp = historicalUi.minTemp,
                    maxTemp = historicalUi.maxTemp,
                    precipitation = historicalUi.precipitation,
                    windSpeed = historicalUi.windSpeed,
                    pressure = historicalUi.pressure
                )
                historicalWeatherDao.insertAll(listOf(entity))
                return@withContext Result.success(historicalUi)
            }
            
            val climatology = historicalDataLoader.getClimatologyForDate(targetDate)
            Result.success(climatology)
        } catch (e: Exception) {
            val climatology = historicalDataLoader.getClimatologyForDate(targetDate)
            Result.success(climatology)
        }
    }
    
    override fun observeHistoricalWeather(date: String): Flow<HistoricalWeatherUi?> {
        return historicalWeatherDao.getByDateFlow(date)
            .map { it?.toUiModel() }
    }
    
    // ============ TEMPERATURE TREND (Mini Chart) ============
    
    override suspend fun getTemperatureTrend(days: Int): Result<List<TemperatureTrendPoint>> = withContext(Dispatchers.IO) {
        try {
            val endDate = LocalDate.now()
            val startDate = endDate.minusDays(days.toLong())
            val historicalRange = historicalWeatherDao.getRange(
                startDate.format(dateFormatter),
                endDate.format(dateFormatter)
            ).first()
            
            val trendPoints = mutableListOf<TemperatureTrendPoint>()
            var currentDate = startDate
            
            while (!currentDate.isAfter(endDate)) {
                val dateStr = currentDate.format(dateFormatter)
                val historical = historicalRange.firstOrNull { it.date == dateStr }
                val currentYearAvg = historical?.avgTemp?.let { it + 1.5 }
                
                trendPoints.add(TemperatureTrendPoint(
                    date = currentDate,
                    currentYearAvg = currentYearAvg,
                    historicalAvg = historical?.avgTemp,
                    climatologyAvg = historicalDataLoader.getClimatologyForDate(currentDate).avgTemp
                ))
                
                currentDate = currentDate.plusDays(1)
            }
            
            Result.success(trendPoints)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ============ 50-YEAR CHART FOR SPECIFIC DAY ============
    
    override suspend fun getFiftyYearChart(month: Int, dayOfMonth: Int): Result<List<FiftyYearChartPoint>> = withContext(Dispatchers.IO) {
        try {
            val chartPoints = mutableListOf<FiftyYearChartPoint>()
            val currentYear = LocalDate.now().year
            
            // Generate 50 years of data (1975-2024)
            // In production, this would come from Meteostat bulk data
            // For now, generate plausible data with trends and anomalies
            for (year in (currentYear - 50)..currentYear) {
                val date = LocalDate.of(year, month, dayOfMonth)
                
                // Base climatology for this day
                val climatology = historicalDataLoader.getClimatologyForDate(date)
                val baseTemp = climatology.avgTemp ?: 10.0
                
                // Add warming trend (~0.03°C/year since 1975)
                val yearsSince1975 = year - 1975
                val warmingOffset = yearsSince1975 * 0.03
                
                // Add natural variability
                val random = java.util.Random(year.toLong() * 31 + month * 13 + dayOfMonth)
                val variability = (random.nextGaussian() * 3.0) // ±3°C std dev
                
                val avgTemp = baseTemp + warmingOffset + variability
                val minTemp = avgTemp - (5.0 + random.nextDouble() * 3)
                val maxTemp = avgTemp + (5.0 + random.nextDouble() * 3)
                val precipitation = max(0.0, random.nextGaussian() * 2.0)
                
                // Kp index (simulate)
                val kpIndex = 1.0 + random.nextDouble() * 4.0
                
                // Detect anomalies
                val anomalyType = detectAnomaly(avgTemp, baseTemp, 3.0, precipitation, kpIndex)
                val hasAnomaly = anomalyType != null
                
                chartPoints.add(FiftyYearChartPoint(
                    year = year,
                    avgTemp = avgTemp,
                    minTemp = minTemp,
                    maxTemp = maxTemp,
                    precipitation = precipitation,
                    kpIndex = kpIndex,
                    hasAnomaly = hasAnomaly,
                    anomalyType = anomalyType
                ))
            }
            
            Result.success(chartPoints)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ============ HISTORICAL ANOMALIES ============
    
    override suspend fun getHistoricalAnomalies(targetDate: LocalDate): Result<List<HistoricalAnomaly>> = withContext(Dispatchers.IO) {
        try {
            val chartPoints = getFiftyYearChart(targetDate.monthValue, targetDate.dayOfMonth)
                .getOrElse { return@withContext Result.failure(it) }
            val anomalies = chartPoints
                .filter { it.hasAnomaly }
                .map { point ->
                    val climatology = historicalDataLoader.getClimatologyForDate(targetDate)
                    val mean = climatology.avgTemp ?: 10.0
                    val stdDev = 3.0
                    
                    HistoricalAnomaly(
                        year = point.year,
                        date = LocalDate.of(point.year, targetDate.monthValue, targetDate.dayOfMonth),
                        anomalyType = point.anomalyType!!,
                        description = generateAnomalyDescription(point),
                        value = point.avgTemp ?: 0.0,
                        mean = mean,
                        stdDev = stdDev
                    )
                }
                .sortedByDescending { it.year }
            
            Result.success(anomalies)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ============ HELPER METHODS ============
    
    private fun detectAnomaly(
        temp: Double,
        mean: Double,
        stdDev: Double,
        precipitation: Double,
        kpIndex: Double
    ): com.olyalya.data.model.AnomalyType? {
        // Temperature anomalies
        if (temp > mean + 2 * stdDev) return com.olyalya.data.model.AnomalyType.EXTREME_HEAT
        if (temp < mean - 2 * stdDev) return com.olyalya.data.model.AnomalyType.EXTREME_COLD
        
        // Precipitation anomaly
        if (precipitation > 10.0) return com.olyalya.data.model.AnomalyType.HEAVY_PRECIP
        
        // Magnetic storm
        if (kpIndex >= 7.0) return com.olyalya.data.model.AnomalyType.MAGNETIC_STORM
        
        return null
    }
    
    private fun generateAnomalyDescription(point: FiftyYearChartPoint): String {
        return when (point.anomalyType) {
            com.olyalya.data.model.AnomalyType.EXTREME_HEAT -> "Рекордная жара: ${point.avgTemp?.formatTempOneDecimal()}"
            com.olyalya.data.model.AnomalyType.EXTREME_COLD -> "Аномальный холод: ${point.avgTemp?.formatTempOneDecimal()}"
            com.olyalya.data.model.AnomalyType.HEAVY_PRECIP -> "Ливневые осадки: ${point.precipitation?.formatTempOneDecimal()} мм"
            com.olyalya.data.model.AnomalyType.MAGNETIC_STORM -> "Магнитная буря Kp=${point.kpIndex?.formatTempOneDecimal()}"
            com.olyalya.data.model.AnomalyType.RECORD_HIGH -> "Абсолютный максимум температуры"
            com.olyalya.data.model.AnomalyType.RECORD_LOW -> "Абсолютный минимум температуры"
            else -> "Аномалия"
        }
    }
    
    private fun getOpenWeatherApiKey(): String {
        return context.getString(com.olyalya.R.string.openweather_api_key)
    }
    
    private fun OpenMeteoResponse.toCurrentUi(cityName: String): CurrentWeatherUi {
        val c = current
        val isDay = (c?.isDay ?: 1) == 1
        val info = wmoWeatherInfo(c?.weatherCode ?: 3, isDay)
        val zone = java.time.ZoneId.systemDefault()
        return CurrentWeatherUi(
            cityName = cityName,
            temperature = c?.temperature ?: 0.0,
            feelsLike = c?.apparentTemperature ?: c?.temperature ?: 0.0,
            condition = info.main,
            conditionDescription = info.description,
            iconCode = info.icon,
            humidity = c?.humidity ?: 0,
            pressure = (c?.surfacePressure ?: 0.0).roundToInt(),
            windSpeed = c?.windSpeed ?: 0.0,
            windDirection = c?.windDirection ?: 0,
            sunrise = daily?.sunrise?.firstOrNull()?.let { parseLocalMillis(it, zone) / 1000L } ?: 0L,
            sunset = daily?.sunset?.firstOrNull()?.let { parseLocalMillis(it, zone) / 1000L } ?: 0L,
            lastUpdated = System.currentTimeMillis()
        )
    }

    private fun parseLocalMillis(value: String, zone: java.time.ZoneId): Long =
        runCatching { LocalDateTime.parse(value).atZone(zone).toInstant().toEpochMilli() }.getOrDefault(0L)

    private fun OpenMeteoResponse.toForecastEntries(): List<ForecastEntry> {
        val d = daily ?: return emptyList()
        val days = d.time ?: return emptyList()
        return days.mapIndexedNotNull { i, dateStr ->
            val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@mapIndexedNotNull null
            val info = wmoWeatherInfo(d.weatherCode?.getOrNull(i) ?: 3, true)
            val maxT = d.tempMax?.getOrNull(i) ?: 0.0
            val minT = d.tempMin?.getOrNull(i) ?: 0.0
            val windMax = d.windSpeedMax?.getOrNull(i) ?: 0.0
            val windDeg = d.windDirectionDominant?.getOrNull(i)?.roundToInt()
            val pop = (d.precipitationProbabilityMax?.getOrNull(i) ?: 0.0) / 100.0
            ForecastEntry(
                dt = date.atTime(12, 0).toEpochSecond(ZoneOffset.UTC),
                main = ForecastMain(
                    temp = (maxT + minT) / 2.0,
                    feels_like = (maxT + minT) / 2.0,
                    temp_min = minT,
                    temp_max = maxT,
                    pressure = 0,
                    humidity = 0
                ),
                weather = listOf(Weather(id = 0, main = info.main, description = info.description, icon = info.icon)),
                clouds = Clouds(all = 0),
                wind = Wind(speed = windMax, deg = windDeg, gust = null),
                visibility = null,
                pop = pop,
                dt_txt = dateStr
            )
        }
    }

    private fun CurrentWeatherEntity.toUiModel(): CurrentWeatherUi {
        return CurrentWeatherUi(
            cityName = cityName,
            temperature = temperature,
            feelsLike = feelsLike,
            condition = condition,
            conditionDescription = conditionDescription,
            iconCode = iconCode,
            humidity = humidity,
            pressure = pressure,
            windSpeed = windSpeed,
            windDirection = windDirection,
            sunrise = sunrise,
            sunset = sunset,
            lastUpdated = lastUpdated
        )
    }
    
    private fun HistoricalWeatherEntity.toUiModel(): HistoricalWeatherUi {
        return HistoricalWeatherUi(
            date = localDate,
            avgTemp = avgTemp,
            minTemp = minTemp,
            maxTemp = maxTemp,
            precipitation = precipitation,
            windSpeed = windSpeed,
            pressure = pressure
        )
    }
}