package com.olyalya.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.olyalya.data.model.CurrentWeatherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrentWeatherDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(weather: CurrentWeatherEntity)
    
    @Query("SELECT * FROM current_weather WHERE id = 1")
    fun getCurrentWeather(): Flow<CurrentWeatherEntity?>
    
    @Query("SELECT * FROM current_weather WHERE id = 1")
    suspend fun getCurrentWeatherOnce(): CurrentWeatherEntity?
    
    @Query("DELETE FROM current_weather")
    suspend fun clear()
}