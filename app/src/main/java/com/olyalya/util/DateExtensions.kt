package com.olyalya.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val russianDateFormatter = DateTimeFormatter.ofPattern("dd MMMM", Locale.forLanguageTag("ru"))
private val shortDateFormatter = DateTimeFormatter.ofPattern("dd.MM", Locale.forLanguageTag("ru"))
private val fullDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))

fun Long.formatTime(): String =
    LocalDateTime.ofInstant(Instant.ofEpochMilli(this), ZoneId.systemDefault()).format(timeFormatter)

fun LocalDate.formatRussian(): String = format(russianDateFormatter)

fun LocalDate.formatShort(): String = format(shortDateFormatter)

fun LocalDate.formatFull(): String = format(fullDateFormatter)

fun LocalDate.isNight(): Boolean {
    val now = LocalTime.now()
    return now.isAfter(LocalTime.of(20, 0)) || now.isBefore(LocalTime.of(6, 0))
}

fun LocalDate.minusFiftyYears(): LocalDate = minusYears(50)
