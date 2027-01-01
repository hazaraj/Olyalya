package com.olyalya.data.local

import android.content.Context
import com.olyalya.R
import com.olyalya.data.model.HistoricalWeatherEntity
import com.olyalya.data.model.HistoricalWeatherUi
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.collections.mutableListOf

class HistoricalDataLoader {
    
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    
    // Load 1975 historical data from pre-bundled CSV
    fun load1975Data(context: Context): List<HistoricalWeatherEntity> {
        val result = mutableListOf<HistoricalWeatherEntity>()
        
        try {
            val inputStream = context.resources.openRawResource(R.raw.rostov_1975_daily)
            val reader = BufferedReader(InputStreamReader(inputStream))
            
            // Skip header
            reader.readLine()
            
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val parts = line!!.split(",")
                if (parts.size >= 7) {
                    val dateStr = parts[0].trim()
                    val tavg = parseDoubleOrNull(parts[1])
                    val tmin = parseDoubleOrNull(parts[2])
                    val tmax = parseDoubleOrNull(parts[3])
                    val prcp = parseDoubleOrNull(parts[4])
                    val wspd = parseDoubleOrNull(parts[5])
                    val pres = parseDoubleOrNull(parts[6])
                    
                    result.add(HistoricalWeatherEntity(
                        date = dateStr,
                        avgTemp = tavg,
                        minTemp = tmin,
                        maxTemp = tmax,
                        precipitation = prcp,
                        windSpeed = wspd,
                        pressure = pres
                    ))
                }
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
            // Return empty list, will use climatology fallback
        }
        
        return result
    }
    
    // Get historical data for specific date (day/month) in 1975
    fun getHistoricalForDate(context: Context, targetDate: LocalDate): HistoricalWeatherUi? {
        val targetMonthDay = "%02d-%02d".format(targetDate.monthValue, targetDate.dayOfMonth)
        val data = load1975Data(context)
        
        return data.firstOrNull { it.date.endsWith(targetMonthDay) }?.let { entity ->
            HistoricalWeatherUi(
                date = LocalDate.parse(entity.date),
                avgTemp = entity.avgTemp,
                minTemp = entity.minTemp,
                maxTemp = entity.maxTemp,
                precipitation = entity.precipitation,
                windSpeed = entity.windSpeed,
                pressure = entity.pressure
            )
        }
    }
    
    // Generate climatological normals as fallback (based on 1991-2020 normals for Rostov)
    fun getClimatologyForDate(targetDate: LocalDate): HistoricalWeatherUi {
        // Rostov-on-Don approximate monthly averages (°C)
        val monthlyNormals = mapOf(
            1 to -3.5, 2 to -3.0, 3 to 2.5, 4 to 10.5, 5 to 17.0, 6 to 21.0,
            7 to 23.5, 8 to 22.5, 9 to 16.5, 10 to 9.5, 11 to 2.5, 12 to -1.5
        )
        
        val baseTemp = monthlyNormals[targetDate.monthValue] ?: 10.0
        // Add ~1.5°C warming offset since 1975
        val adjustedTemp = baseTemp - 1.5
        
        return HistoricalWeatherUi(
            date = LocalDate.of(1975, targetDate.monthValue, targetDate.dayOfMonth),
            avgTemp = adjustedTemp,
            minTemp = adjustedTemp - 5.0,
            maxTemp = adjustedTemp + 5.0,
            precipitation = 0.0,
            windSpeed = 3.0,
            pressure = 1015.0
        )
    }
    
    private fun parseDoubleOrNull(str: String): Double? {
        return try {
            str.trim().toDoubleOrNull()
        } catch (e: Exception) {
            null
        }
    }
}