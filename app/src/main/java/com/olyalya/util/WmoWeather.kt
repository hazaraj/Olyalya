package com.olyalya.util

data class WmoWeatherInfo(val main: String, val description: String, val icon: String)

// WMO weather code (Open-Meteo) -> OpenWeather-совместимые condition/иконка для UI
fun wmoWeatherInfo(code: Int, isDay: Boolean): WmoWeatherInfo {
    val d = if (isDay) "d" else "n"
    return when (code) {
        0 -> WmoWeatherInfo("Clear", "Ясно", "01$d")
        1 -> WmoWeatherInfo("Clouds", "Преимущественно ясно", "02$d")
        2 -> WmoWeatherInfo("Clouds", "Переменная облачность", "03$d")
        3 -> WmoWeatherInfo("Clouds", "Пасмурно", "04$d")
        45 -> WmoWeatherInfo("Mist", "Туман", "50$d")
        48 -> WmoWeatherInfo("Mist", "Туман с изморозью", "50$d")
        51 -> WmoWeatherInfo("Drizzle", "Слабая морось", "09$d")
        53 -> WmoWeatherInfo("Drizzle", "Морось", "09$d")
        55 -> WmoWeatherInfo("Drizzle", "Сильная морось", "09$d")
        56, 57 -> WmoWeatherInfo("Drizzle", "Ледяная морось", "09$d")
        61 -> WmoWeatherInfo("Rain", "Небольшой дождь", "10$d")
        63 -> WmoWeatherInfo("Rain", "Дождь", "10$d")
        65 -> WmoWeatherInfo("Rain", "Сильный дождь", "10$d")
        66, 67 -> WmoWeatherInfo("Rain", "Ледяной дождь", "10$d")
        71 -> WmoWeatherInfo("Snow", "Небольшой снег", "13$d")
        73 -> WmoWeatherInfo("Snow", "Снег", "13$d")
        75 -> WmoWeatherInfo("Snow", "Сильный снег", "13$d")
        77 -> WmoWeatherInfo("Snow", "Снежная крупа", "13$d")
        80 -> WmoWeatherInfo("Rain", "Небольшой ливень", "09$d")
        81 -> WmoWeatherInfo("Rain", "Ливень", "09$d")
        82 -> WmoWeatherInfo("Rain", "Сильный ливень", "09$d")
        85, 86 -> WmoWeatherInfo("Snow", "Снегопад", "13$d")
        95 -> WmoWeatherInfo("Thunderstorm", "Гроза", "11$d")
        96, 99 -> WmoWeatherInfo("Thunderstorm", "Гроза с градом", "11$d")
        else -> WmoWeatherInfo("Clouds", "Облачно", "03$d")
    }
}
