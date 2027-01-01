package com.olyalya.data.model

import com.squareup.moshi.Json

// Historical events from muffinlabs.com
data class HistoryResponse(
    val date: String,
    val url: String,
    val data: HistoryData
)

data class HistoryData(
    val Events: List<HistoryEvent>,
    val Births: List<HistoryEvent>,
    val Deaths: List<HistoryEvent>,
    val Holidays: List<HistoryEvent>
)

data class HistoryEvent(
    val year: String,
    val text: String,
    val html: String?,
    val links: List<HistoryLink>?
) {
    val yearInt: Int?
        get() = year.replace("BC", "").replace("AD", "").trim().toIntOrNull()?.let { 
            if (year.contains("BC")) -it else it 
        }
    
    val displayText: String
        get() = text
}

data class HistoryLink(
    val title: String,
    val link: String
)

// Holidays from date.nager.at
typealias HolidayResponse = List<Holiday>

data class Holiday(
    val date: String,
    val localName: String,
    val name: String,
    val countryCode: String,
    val fixed: Boolean,
    val global: Boolean,
    val counties: List<String>?,
    val launchYear: Int?,
    val types: List<String>
) {
    val localDate: java.time.LocalDate
        get() = java.time.LocalDate.parse(date)
    
    val isPublicHoliday: Boolean
        get() = types.contains("Public")
    
    val isObservance: Boolean
        get() = types.contains("Observance")
}

// UI Models
data class HistoryUiState(
    val events: List<HistoryEvent>,      // 5-10 key historical events
    val births: List<HistoryEvent>,      // 3-5 famous births
    val deaths: List<HistoryEvent>,      // 3-5 famous deaths
    val holidays: List<Holiday>          // Top 3 global holidays today
)

data class HolidayUiState(
    val ruHolidays: List<Holiday>,
    val worldHolidays: List<Holiday>     // Top 3 from major countries
)