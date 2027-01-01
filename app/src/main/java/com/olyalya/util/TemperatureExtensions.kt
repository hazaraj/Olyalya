package com.olyalya.util

object TemperatureExtensions {
    
    fun Double.formatTemp(): String {
        return "${this.roundToInt()}°"
    }
    
    fun Double.formatTempWithSign(): String {
        val sign = if (this > 0) "+" else ""
        return "$sign${this.roundToInt()}°"
    }
    
    fun Double.formatTempDiff(): String {
        val sign = if (this > 0) "+" else ""
        return "$sign${this.roundToInt()}°"
    }
    
    fun Double.formatTempOneDecimal(): String {
        return String.format("%.1f°", this)
    }
    
    fun Int.formatTemp(): String {
        return "$this°"
    }
}