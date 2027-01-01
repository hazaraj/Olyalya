package com.olyalya.data.api

import com.olyalya.data.model.HistoryResponse
import com.olyalya.data.model.HolidayResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface HistoryApi {
    
    // muffinlabs.com - Historical events on this day
    // Example: https://history.muffinlabs.com/date/1/1
    @GET("date/{month}/{day}")
    suspend fun getHistoricalEvents(
        @Path("month") month: Int,
        @Path("day") day: Int
    ): HistoryResponse
}

interface HolidayApi {
    
    // date.nager.at - Public holidays by country
    // Example: https://date.nager.at/api/v3/PublicHolidays/2027/RU
    @GET("api/v3/PublicHolidays/{year}/{countryCode}")
    suspend fun getHolidays(
        @Path("year") year: Int,
        @Path("countryCode") countryCode: String
    ): HolidayResponse?
}