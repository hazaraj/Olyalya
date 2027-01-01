package com.olyalya.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateExtensions {
    
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMMM", Locale.forLanguageTag("ru"))
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd.MM", Locale.forLanguageTag("ru"))
    private val fullDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))
    
    fun Long.formatTime(): String {
        return LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(this), ZoneId.systemDefault())
            .format(timeFormatter)
    }
    
    fun LocalDate.formatRussian(): String {
        return format(dateFormatter)
    }
    
    fun LocalDate.formatShort(): String {
        return format(shortDateFormatter)
    }
    
    fun LocalDate.formatFull(): String {
        return format(fullDateFormatter)
    }
    
    fun LocalDate.isNight(): Boolean {
        val now = LocalTime.now()
        return now.isAfter(LocalTime.of(20, 0)) || now.isBefore(LocalTime.of(6, 0))
    }
    
    fun LocalDate.minusFiftyYears(): LocalDate {
        return this.minusYears(50)
    }
}