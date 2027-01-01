package com.olyalya.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.olyalya.data.model.HistoricalWeatherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoricalWeatherDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(weatherList: List<HistoricalWeatherEntity>)
    
    @Query("SELECT * FROM historical_weather WHERE date = :date")
    suspend fun getByDate(date: String): HistoricalWeatherEntity?
    
    @Query("SELECT * FROM historical_weather WHERE date = :date")
    fun getByDateFlow(date: String): Flow<HistoricalWeatherEntity?>
    
    @Query("SELECT * FROM historical_weather ORDER BY date ASC")
    fun getAll(): Flow<List<HistoricalWeatherEntity>>
    
    @Query("SELECT * FROM historical_weather WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getRange(startDate: String, endDate: String): Flow<List<HistoricalWeatherEntity>>
    
    @Query("DELETE FROM historical_weather")
    suspend fun clear()
}