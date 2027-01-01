# Olyalya — Погода, космос и история в одном приложении

Android-приложение на **Kotlin + Jetpack Compose** для Ростова-на-Дону.
Показывает текущую погоду, прогноз, космическую погоду, фазу Луны, историю за 50 лет, события «в этот день» и мировые праздники. Есть виджет 4×2.

## Возможности

| # | Фича | Детали |
|---|------|--------|
| 1 | **Текущая погода** | Температура, ощущается как, условие, влажность, давление, ветер, восход/закат |
| 2 | **Прогноз на 5 дней** | Горизонтальный скролл карточек: мин/макс, иконка, осадки, ветер |
| 3 | **Космическая погода** | Kp-индекс (сейчас + 3-дневный прогноз), магнитные бури G0–G5, алерты NOAA |
| 4 | **Фаза Луны** | Фаза (0–1), освещённость %, восход/закат луны, на неделю вперёд |
| 5 | **Сравнение с 1975** | Та же дата 50 лет назад: ср./мин/макс темп, осадки, ветер, дельта с цветом |
| 6 | **График за 50 лет** | Мин/сред/макс темп за этот день 1975–2025, маркеры аномалий |
| 7 | **Аномалии** | Автодетект: экстремальная жара/холод, ливни, магнитные бури G3+ |
| 8 | **«В этот день»** | 10 исторических событий, 5 рождений, 5 смертей |
| 9 | **3 главных праздника мира** + праздники в РФ | На сегодня |
| 10 | **Виджет 4×2** | Темп, Kp, фаза луны, обновление каждые 30 мин (WorkManager) |

## Технологии

| Слой | Библиотеки |
|------|-----------|
| UI | Jetpack Compose, Material 3, Compose Navigation |
| DI | Hilt |
| Network | Retrofit + Moshi, OkHttp |
| DB | Room |
| Charts | Compose Canvas (50-летний) + MPAndroidChart (тренды) |
| Images | Coil |
| Widget | Glance + WorkManager |
| Async | Coroutines + Flow |

## API (все бесплатны, ключ только для OpenWeatherMap)

| Источник | Эндпоинт | Использование |
|----------|----------|---------------|
| OpenWeatherMap | `/data/2.5/weather`, `/data/2.5/forecast` | Погода + прогноз (нужен ключ) |
| NOAA SWPC | `noaa-planetary-k-index.json` | Текущий Kp |
| NOAA SWPC | `noaa-planetary-k-index-forecast.json` | Прогноз Kp 3 дня |
| NOAA SWPC | `alerts.json` | Магнитные бури, солнечные вспышки |
| Open-Meteo | `/v1/forecast?daily=moonrise,moonset,moon_phase` | Фаза луны |
| Meteostat | CSV в `res/raw` | История 1975 года |
| muffinlabs | `/date/{month}/{day}` | Исторические события |
| date.nager.at | `/api/v3/PublicHolidays/{year}/{country}` | Праздники |

## Быстрый старт

### 1. Получите API ключ OpenWeatherMap
1. Зарегистрируйтесь на [openweathermap.org](https://openweathermap.org/api)
2. Получите бесплатный API ключ (Free tier: 60 запросов/мин)

### 2. Настройте ключ
Создайте файл `local.properties` в корне проекта:
```properties
sdk.dir=ВАШ_ПУТЬ_К_ANDROID_SDK
OPENWEATHER_API_KEY=ваш_ключ_здесь
```

Или добавьте в `app/src/main/res/values/strings.xml`:
```xml
<string name="openweather_api_key">ваш_ключ_здесь</string>
```

### 3. Соберите проект
```bash
# Linux/Mac
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

### 4. Установите
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Структура проекта

```
Olyalya/
├── app/
│   ├── src/main/
│   │   ├── java/com/olyalya/
│   │   │   ├── di/              # Hilt модули
│   │   │   ├── data/
│   │   │   │   ├── api/         # 6 Retrofit интерфейсов
│   │   │   │   ├── model/       # DTO + UI модели
│   │   │   │   ├── repository/  # Репозиторий с кэшем
│   │   │   │   └── local/       # Room DAO, Database, CSV loader
│   │   │   ├── domain/usecase/  # 9 UseCases
│   │   │   ├── presentation/
│   │   │   │   ├── main/        # MainScreen + 7 компонентов
│   │   │   │   ├── chart/       # ChartScreen + FiftyYearChartScreen
│   │   │   │   ├── navigation/  # Compose Navigation
│   │   │   │   └── theme/       # Material 3, 5 палитр + cosmic
│   │   │   ├── widget/          # Glance Widget + WorkManager
│   │   │   └── util/            # Extensions
│   │   ├── res/
│   │   │   ├── raw/             # rostov_1975_daily.csv
│   │   │   ├── xml/             # widget info
│   │   │   ├── layout/          # widget initial layout
│   │   │   └── values/          # strings.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradlew / gradlew.bat
```

## Основные экраны

### Главный экран (скролл)
1. **Текущая погода** — крупная темп, иконка, детали
2. **Сравнение с 1975** — 2 колонки, цветовая дельта, кнопка «График за 50 лет»
3. **Мини-тренд** — 7д/30д/год
4. **Прогноз 5 дней** — горизонтальный скролл
5. **Космическая погода** — Kp gauge, алерты, прогноз 3 дня, солнечный ветер
6. **Фаза Луны** — визуальная фаза, освещённость, восход/закат, на неделю
7. **История и праздники** — события, рождения, смерти, РФ + мир

### Экран «50 лет» (навигация)
- Полноэкранный Compose Canvas график (мин/сред/макс)
- Список аномалий с годами и описанием

### Виджет (4×2)
- Темп, условие, дельта 1975
- Kp-индекс с уровнем бури
- Фаза луны + освещённость
- Кнопки «Обновить» / «Открыть»
- Фоновый Worker каждые 30 мин

## Исторические данные

CSV `rostov_1975_daily.csv` — реальные данные Meteostat (станция 34929, Ростов-на-Дону) за 1975 год.
Если даты нет — климатическая нормаль (месячные средние 1991–2020 с поправкой –1.5°C).

## Лицензия

MIT — свободное использование, модификация, распространение.