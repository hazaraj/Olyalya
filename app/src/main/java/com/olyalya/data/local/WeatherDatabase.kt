package com.olyalya.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.olyalya.data.model.CurrentWeatherEntity
import com.olyalya.data.model.HistoricalWeatherEntity

@Database(
    entities = [CurrentWeatherEntity::class, HistoricalWeatherEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WeatherDatabase : RoomDatabase() {
    
    abstract fun currentWeatherDao(): CurrentWeatherDao
    abstract fun historicalWeatherDao(): HistoricalWeatherDao
    
    companion object {
        @Volatile
        private var INSTANCE: WeatherDatabase? = null
        
        fun getInstance(context: Context): WeatherDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WeatherDatabase::class.java,
                    "weather_database"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}