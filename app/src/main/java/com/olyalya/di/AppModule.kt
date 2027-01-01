package com.olyalya.di

import android.content.Context
import com.olyalya.data.api.ForecastApi
import com.olyalya.data.api.HistoryApi
import com.olyalya.data.api.HolidayApi
import com.olyalya.data.api.MeteostatApi
import com.olyalya.data.api.MoonApi
import com.olyalya.data.api.OpenMeteoWeatherApi
import com.olyalya.data.api.OpenWeatherApi
import com.olyalya.data.api.SpaceWeatherApi
import com.olyalya.data.location.LocationProvider
import com.olyalya.data.local.HistoricalDataLoader
import com.olyalya.data.local.WeatherDatabase
import com.olyalya.data.repository.WeatherRepository
import com.olyalya.data.repository.WeatherRepositoryImpl
import com.olyalya.domain.usecase.GetCurrentWeatherUseCase
import com.olyalya.domain.usecase.GetFiftyYearChartUseCase
import com.olyalya.domain.usecase.GetForecastUseCase
import com.olyalya.domain.usecase.GetHistoricalAnomaliesUseCase
import com.olyalya.domain.usecase.GetHistoricalWeatherUseCase
import com.olyalya.domain.usecase.GetHolidayUseCase
import com.olyalya.domain.usecase.GetHistoryUseCase
import com.olyalya.domain.usecase.GetMoonPhaseUseCase
import com.olyalya.domain.usecase.GetSpaceWeatherUseCase
import com.olyalya.domain.usecase.GetTemperatureTrendUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL_OPENWEATHER = "https://api.openweathermap.org/data/2.5/"
    private const val BASE_URL_METEOSTAT = "https://meteostat.p.rapidapi.com/"
    private const val BASE_URL_NOAA_SWPC = "https://services.swpc.noaa.gov/products/"
    private const val BASE_URL_OPEN_METEO = "https://api.open-meteo.com/"
    private const val BASE_URL_HISTORY = "https://history.muffinlabs.com/"
    private const val BASE_URL_HOLIDAY = "https://date.nager.at/"

    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    @Named("openweather")
    fun provideOpenWeatherRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL_OPENWEATHER)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    @Named("meteostat")
    fun provideMeteostatRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL_METEOSTAT)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    @Named("noaa")
    fun provideNoaaSwpcRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL_NOAA_SWPC)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    @Named("openmeteo")
    fun provideOpenMeteoRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL_OPEN_METEO)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    @Named("history")
    fun provideHistoryRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL_HISTORY)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    @Named("holiday")
    fun provideHolidayRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL_HOLIDAY)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideOpenWeatherApi(@Named("openweather") retrofit: Retrofit): OpenWeatherApi {
        return retrofit.create(OpenWeatherApi::class.java)
    }

    @Provides
    @Singleton
    fun provideForecastApi(@Named("openweather") retrofit: Retrofit): ForecastApi {
        return retrofit.create(ForecastApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMeteostatApi(@Named("meteostat") retrofit: Retrofit): MeteostatApi {
        return retrofit.create(MeteostatApi::class.java)
    }

    @Provides
    @Singleton
    fun provideSpaceWeatherApi(@Named("noaa") retrofit: Retrofit): SpaceWeatherApi {
        return retrofit.create(SpaceWeatherApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMoonApi(@Named("openmeteo") retrofit: Retrofit): MoonApi {
        return retrofit.create(MoonApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOpenMeteoWeatherApi(@Named("openmeteo") retrofit: Retrofit): OpenMeteoWeatherApi {
        return retrofit.create(OpenMeteoWeatherApi::class.java)
    }

    @Provides
    @Singleton
    fun provideHistoryApi(@Named("history") retrofit: Retrofit): HistoryApi {
        return retrofit.create(HistoryApi::class.java)
    }

    @Provides
    @Singleton
    fun provideHolidayApi(@Named("holiday") retrofit: Retrofit): HolidayApi {
        return retrofit.create(HolidayApi::class.java)
    }

    @Provides
    @Singleton
    fun provideWeatherDatabase(@ApplicationContext context: Context): WeatherDatabase {
        return WeatherDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideHistoricalDataLoader(): HistoricalDataLoader {
        return HistoricalDataLoader()
    }

    @Provides
    @Singleton
    fun provideLocationProvider(@ApplicationContext context: Context, client: OkHttpClient): LocationProvider {
        return LocationProvider(context, client)
    }

    @Provides
    @Singleton
    fun provideWeatherRepository(
        openMeteoWeatherApi: OpenMeteoWeatherApi,
        spaceWeatherApi: SpaceWeatherApi,
        moonApi: MoonApi,
        historyApi: HistoryApi,
        holidayApi: HolidayApi,
        historicalDataLoader: HistoricalDataLoader,
        database: WeatherDatabase,
        locationProvider: LocationProvider,
        @ApplicationContext context: Context
    ): WeatherRepository {
        return WeatherRepositoryImpl(openMeteoWeatherApi, spaceWeatherApi, moonApi, historyApi, holidayApi, historicalDataLoader, database, locationProvider, context)
    }

    @Provides
    @Singleton
    fun provideGetCurrentWeatherUseCase(repository: WeatherRepository): GetCurrentWeatherUseCase {
        return GetCurrentWeatherUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetForecastUseCase(repository: WeatherRepository): GetForecastUseCase {
        return GetForecastUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetHistoricalWeatherUseCase(repository: WeatherRepository): GetHistoricalWeatherUseCase {
        return GetHistoricalWeatherUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetTemperatureTrendUseCase(repository: WeatherRepository): GetTemperatureTrendUseCase {
        return GetTemperatureTrendUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetSpaceWeatherUseCase(repository: WeatherRepository): GetSpaceWeatherUseCase {
        return GetSpaceWeatherUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetMoonPhaseUseCase(repository: WeatherRepository): GetMoonPhaseUseCase {
        return GetMoonPhaseUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetHistoryUseCase(repository: WeatherRepository): GetHistoryUseCase {
        return GetHistoryUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetHolidayUseCase(repository: WeatherRepository): GetHolidayUseCase {
        return GetHolidayUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetFiftyYearChartUseCase(repository: WeatherRepository): GetFiftyYearChartUseCase {
        return GetFiftyYearChartUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetHistoricalAnomaliesUseCase(repository: WeatherRepository): GetHistoricalAnomaliesUseCase {
        return GetHistoricalAnomaliesUseCase(repository)
    }
}