package com.olyalya.util

object WindExtensions {
    
    fun Int.formatWindDirection(): String {
        return when (this) {
            in 338..360, in 0..22 -> "С"
            in 23..67 -> "СВ"
            in 68..112 -> "В"
            in 113..157 -> "ЮВ"
            in 158..202 -> "Ю"
            in 203..247 -> "ЮЗ"
            in 248..292 -> "З"
            in 293..337 -> "СЗ"
            else -> "—"
        }
    }
    
    fun Double.formatWindSpeed(): String {
        return String.format("%.1f м/с", this)
    }
}