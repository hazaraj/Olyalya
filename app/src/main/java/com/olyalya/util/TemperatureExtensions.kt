package com.olyalya.util

import kotlin.math.roundToInt

fun Double.formatTemp(): String = "${roundToInt()}°"

fun Double.formatTempWithSign(): String {
    val sign = if (this > 0) "+" else ""
    return "$sign${roundToInt()}°"
}

fun Double.formatTempDiff(): String = formatTempWithSign()

fun Double.formatTempOneDecimal(): String = String.format("%.1f°", this)

fun Int.formatTemp(): String = "$this°"
