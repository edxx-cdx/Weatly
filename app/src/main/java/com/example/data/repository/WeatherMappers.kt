package com.example.data.repository

import com.example.model.AirQualityData
import com.example.model.AlertSeverityLevel
import com.example.model.AqiSeverity
import com.example.model.DailyForecastItem
import com.example.model.FabricBadge
import com.example.model.GarmentVisualType
import com.example.model.HourlyForecastItem
import com.example.model.OpenMeteoAirQualityResponse
import com.example.model.OpenMeteoForecastResponse
import com.example.model.OutfitRecommendation
import com.example.model.PollenCategoryDetail
import com.example.model.PollenData
import com.example.model.PollutantReading
import com.example.model.RadarFrame
import com.example.model.RadarMapsData
import com.example.model.RainViewerMapsResponse
import com.example.model.TemperatureUnit
import com.example.model.WeatherAlertItem
import com.example.model.WeatherForecastData
import com.example.model.WindSpeedUnit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

enum class WeatherVisualKind {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    THUNDERSTORM
}

object WeatherMappers {

    fun convertTemp(celsius: Double, unit: TemperatureUnit): Int {
        return when (unit) {
            TemperatureUnit.CELSIUS -> celsius.roundToInt()
            TemperatureUnit.FAHRENHEIT -> (celsius * 9.0 / 5.0 + 32.0).roundToInt()
        }
    }

    fun formatTempValue(celsius: Double, unit: TemperatureUnit): String {
        return "${convertTemp(celsius, unit)}°"
    }

    fun formatWindSpeed(kmh: Double, unit: WindSpeedUnit): String {
        return when (unit) {
            WindSpeedUnit.KMH -> "${kmh.roundToInt()} km/h"
            WindSpeedUnit.MPH -> "${(kmh * 0.621371).roundToInt()} mph"
            WindSpeedUnit.MS -> "${String.format(Locale.US, "%.1f", kmh / 3.6)} m/s"
        }
    }

    fun weatherVisualKind(code: Int, isDay: Boolean = true): WeatherVisualKind {
        return when (code) {
            0 -> if (isDay) WeatherVisualKind.CLEAR_DAY else WeatherVisualKind.CLEAR_NIGHT
            1, 2 -> WeatherVisualKind.PARTLY_CLOUDY
            3 -> WeatherVisualKind.CLOUDY
            45, 48 -> WeatherVisualKind.FOG
            51, 53, 55, 56, 57 -> WeatherVisualKind.DRIZZLE
            61, 63, 65, 66, 67, 80, 81, 82 -> WeatherVisualKind.RAIN
            71, 73, 75, 77, 85, 86 -> WeatherVisualKind.SNOW
            95, 96, 99 -> WeatherVisualKind.THUNDERSTORM
            else -> WeatherVisualKind.CLOUDY
        }
    }

    fun wmoConditionSummary(code: Int, cloudCover: Int): String {
        return when (code) {
            0 -> "Clear, crisp sky"
            1 -> "Mainly clear skies"
            2 -> "Partly cloudy conditions"
            3 -> if (cloudCover >= 85) "Cloudy, overcast conditions" else "Mostly cloudy skies"
            45, 48 -> "Fog and reduced visibility"
            51, 53, 55 -> "Light drizzle and damp air"
            56, 57 -> "Freezing drizzle conditions"
            61 -> "Light intermittent rain"
            63 -> "Moderate steady rainfall"
            65 -> "Heavy rain showers"
            66, 67 -> "Freezing rain advisory"
            71 -> "Light snowfall"
            73 -> "Moderate snowfall"
            75 -> "Heavy snow accumulation"
            77 -> "Fine snow grains"
            80, 81, 82 -> "Passing rain showers"
            85, 86 -> "Snow showers"
            95 -> "Thunderstorms nearby"
            96, 99 -> "Severe thunderstorm with hail"
            else -> "Cloudy, overcast conditions"
        }
    }

    fun toForecastData(
        cityName: String,
        dto: OpenMeteoForecastResponse,
        fetchedAtMillis: Long
    ): WeatherForecastData {
        val current = dto.current
        val hourlyDto = dto.hourly
        val dailyDto = dto.daily

        val nowIso = current?.time ?: ""
        val currentHourPrefix = nowIso.take(13)

        val hourlyList = mutableListOf<HourlyForecastItem>()
        var currentPrecipProb = 0
        var currentUv = 0.0
        var currentVisibility = 10000.0

        if (hourlyDto != null) {
            val times = hourlyDto.time
            val startIdx = times.indexOfFirst { it.startsWith(currentHourPrefix) }.coerceAtLeast(0)
            currentPrecipProb = hourlyDto.precipitationProbability.getOrNull(startIdx) ?: 0
            currentUv = hourlyDto.uvIndex.getOrNull(startIdx) ?: 0.0
            currentVisibility = hourlyDto.visibility.getOrNull(startIdx) ?: 10000.0

            val endIdx = (startIdx + 24).coerceAtMost(times.size)
            for (i in startIdx until endIdx) {
                val timeStr = times[i]
                hourlyList += HourlyForecastItem(
                    timeIso = timeStr,
                    hourLabel = if (i == startIdx) "NOW" else timeStr.substringAfter("T").take(5),
                    temperatureC = hourlyDto.temperature2m.getOrNull(i) ?: 0.0,
                    apparentTemperatureC = hourlyDto.apparentTemperature.getOrNull(i) ?: 0.0,
                    precipitationProbability = hourlyDto.precipitationProbability.getOrNull(i) ?: 0,
                    precipitationMm = hourlyDto.precipitation.getOrNull(i) ?: 0.0,
                    weatherCode = hourlyDto.weatherCode.getOrNull(i) ?: 3,
                    cloudCover = hourlyDto.cloudCover.getOrNull(i) ?: 0,
                    uvIndex = hourlyDto.uvIndex.getOrNull(i) ?: 0.0,
                    windSpeedKmh = hourlyDto.windSpeed10m.getOrNull(i) ?: 0.0
                )
            }
        }

        val dailyList = mutableListOf<DailyForecastItem>()
        if (dailyDto != null) {
            val dates = dailyDto.time
            for (i in dates.indices) {
                val d = dates[i]
                dailyList += DailyForecastItem(
                    dateIso = d,
                    dayLabel = formatDayLabel(d, i == 0),
                    weatherCode = dailyDto.weatherCode.getOrNull(i) ?: 3,
                    minTempC = dailyDto.temperature2mMin.getOrNull(i) ?: 0.0,
                    maxTempC = dailyDto.temperature2mMax.getOrNull(i) ?: 0.0,
                    precipitationProbabilityMax = dailyDto.precipitationProbabilityMax.getOrNull(i) ?: 0,
                    precipitationSumMm = dailyDto.precipitationSum.getOrNull(i) ?: 0.0,
                    uvIndexMax = dailyDto.uvIndexMax.getOrNull(i) ?: 0.0,
                    windSpeedMaxKmh = dailyDto.windSpeed10mMax.getOrNull(i) ?: 0.0,
                    sunriseIso = dailyDto.sunrise.getOrNull(i),
                    sunsetIso = dailyDto.sunset.getOrNull(i)
                )
            }
        }

        val code = current?.weatherCode ?: 3
        val cloudCover = current?.cloudCover ?: 0

        return WeatherForecastData(
            cityName = cityName,
            latitude = dto.latitude,
            longitude = dto.longitude,
            timezone = dto.timezone,
            observedLabel = formatObservedDateLabel(nowIso),
            temperatureC = current?.temperature2m ?: 0.0,
            apparentTemperatureC = current?.apparentTemperature ?: 0.0,
            humidityPercent = current?.relativeHumidity2m ?: 0,
            precipitationProbabilityPercent = currentPrecipProb,
            precipitationMm = current?.precipitation ?: 0.0,
            rainMm = current?.rain ?: 0.0,
            snowfallCm = current?.snowfall ?: 0.0,
            cloudCoverPercent = cloudCover,
            uvIndex = currentUv,
            windSpeedKmh = current?.windSpeed10m ?: 0.0,
            windGustsKmh = current?.windGusts10m ?: 0.0,
            windDirectionDeg = current?.windDirection10m ?: 0,
            pressureHpa = current?.surfacePressure ?: 1013.0,
            visibilityMeters = currentVisibility,
            weatherCode = code,
            isDay = (current?.isDay ?: 1) == 1,
            conditionSummary = wmoConditionSummary(code, cloudCover),
            hourly = hourlyList,
            daily = dailyList,
            fetchedAtMillis = fetchedAtMillis
        )
    }

    fun toAirQualityData(
        cityName: String,
        dto: OpenMeteoAirQualityResponse,
        fetchedAtMillis: Long
    ): AirQualityData {
        val c = dto.current
        val coUg = c?.carbonMonoxide ?: 0.0
        val no2Ug = c?.nitrogenDioxide ?: 0.0
        val o3Ug = c?.ozone ?: 0.0
        val pm10Ug = c?.pm10 ?: 0.0
        val pm25Ug = c?.pm25 ?: 0.0
        val so2Ug = c?.sulphurDioxide ?: 0.0

        // Standard gas conversions at 25°C, 1 atm:
        // CO: 1 ppm ≈ 1145 ug/m3
        // NO2: 1 ppb ≈ 1.88 ug/m3
        // O3: 1 ppb ≈ 1.96 ug/m3
        // SO2: 1 ppb ≈ 2.62 ug/m3
        val coPpm = coUg / 1145.0
        val no2Ppb = (no2Ug / 1.88).roundToInt()
        val o3Ppb = (o3Ug / 1.96).roundToInt()
        val so2Ppb = (so2Ug / 2.62).roundToInt()

        val coNorm = (coPpm / 4.0).toFloat().coerceIn(0.03f, 1f)
        val no2Norm = (no2Ug / 120.0).toFloat().coerceIn(0.03f, 1f)
        val o3Norm = (o3Ug / 180.0).toFloat().coerceIn(0.03f, 1f)
        val pm10Norm = (pm10Ug / 100.0).toFloat().coerceIn(0.03f, 1f)
        val pm25Norm = (pm25Ug / 50.0).toFloat().coerceIn(0.03f, 1f)
        val so2Norm = (so2Ug / 100.0).toFloat().coerceIn(0.03f, 1f)

        val coReading = PollutantReading(
            symbol = "CO",
            fullName = "Carbon Monoxide",
            rawUgM3 = coUg,
            formattedValue = String.format(Locale.US, "%.2f", coPpm),
            unitLabel = "ppm",
            normalizedLevel = coNorm
        )
        val no2Reading = PollutantReading(
            symbol = "NO₂",
            fullName = "Nitrogen Dioxide",
            rawUgM3 = no2Ug,
            formattedValue = "$no2Ppb",
            unitLabel = "ppb",
            normalizedLevel = no2Norm
        )
        val o3Reading = PollutantReading(
            symbol = "O₃",
            fullName = "Ozone (O₃)",
            rawUgM3 = o3Ug,
            formattedValue = "$o3Ppb",
            unitLabel = "ppb",
            normalizedLevel = o3Norm
        )
        val pm10Reading = PollutantReading(
            symbol = "PM₁₀",
            fullName = "Coarse Particulate Matter",
            rawUgM3 = pm10Ug,
            formattedValue = String.format(Locale.US, "%.1f", pm10Ug),
            unitLabel = "μg/m³",
            normalizedLevel = pm10Norm
        )
        val pm25Reading = PollutantReading(
            symbol = "PM₂.₅",
            fullName = "Fine Particulate Matter",
            rawUgM3 = pm25Ug,
            formattedValue = String.format(Locale.US, "%.1f", pm25Ug),
            unitLabel = "μg/m³",
            normalizedLevel = pm25Norm
        )
        val so2Reading = PollutantReading(
            symbol = "SO₂",
            fullName = "Sulfur Dioxide (SO₂)",
            rawUgM3 = so2Ug,
            formattedValue = "$so2Ppb",
            unitLabel = "ppb",
            normalizedLevel = so2Norm
        )

        val readings = listOf(coReading, no2Reading, o3Reading, pm10Reading, pm25Reading, so2Reading)
        val dominant = readings.maxByOrNull { it.normalizedLevel } ?: pm25Reading

        val eaqi = c?.europeanAqi ?: ((pm25Norm * 80f).roundToInt().coerceIn(1, 120))
        val severity = when {
            eaqi <= 20 -> AqiSeverity.GOOD
            eaqi <= 40 -> AqiSeverity.FAIR
            eaqi <= 60 -> AqiSeverity.MODERATE
            eaqi <= 80 -> AqiSeverity.POOR
            eaqi <= 100 -> AqiSeverity.VERY_POOR
            else -> AqiSeverity.HAZARDOUS
        }
        val spectrum = (eaqi / 120f).coerceIn(0.04f, 0.96f)

        return AirQualityData(
            cityName = cityName,
            aqiScore = eaqi,
            usAqi = c?.usAqi,
            severity = severity,
            spectrumFraction = spectrum,
            dominantPollutantName = dominant.fullName,
            coReading = coReading,
            no2Reading = no2Reading,
            o3Reading = o3Reading,
            pm10Reading = pm10Reading,
            pm25Reading = pm25Reading,
            so2Reading = so2Reading,
            fetchedAtMillis = fetchedAtMillis
        )
    }

    fun toPollenData(
        cityName: String,
        dto: OpenMeteoAirQualityResponse,
        fetchedAtMillis: Long
    ): PollenData {
        val c = dto.current
        val grass = c?.grassPollen
        val birch = c?.birchPollen
        val alder = c?.alderPollen
        val olive = c?.olivePollen
        val mugwort = c?.mugwortPollen
        val ragweed = c?.ragweedPollen

        val allValues = listOf(grass, birch, alder, olive, mugwort, ragweed)
        val hasAnyData = allValues.any { it != null }

        fun levelFromGrains(grains: Double?, scaleMax: Double): Pair<Int, String> {
            val g = grains ?: 0.0
            return when {
                g <= 0.5 -> 0 to "None"
                g < scaleMax * 0.15 -> 1 to "Low"
                g < scaleMax * 0.35 -> 2 to "Low"
                g < scaleMax * 0.60 -> 3 to "Moderate"
                g < scaleMax * 0.85 -> 4 to "High"
                else -> 5 to "Very High"
            }
        }

        val treeMax = listOfNotNull(birch, alder, olive).maxOrNull()
        val weedMax = listOfNotNull(mugwort, ragweed).maxOrNull()

        val (grassLevel, grassSev) = levelFromGrains(grass, 100.0)
        val (treeLevel, treeSev) = levelFromGrains(treeMax, 120.0)
        val (weedLevel, weedSev) = levelFromGrains(weedMax, 60.0)

        val grassSummary = PollenCategoryDetail("Grass Pollen", "Grass", grass, grassLevel, grassSev)
        val treeSummary = PollenCategoryDetail("Tree Pollen", "Tree", treeMax, treeLevel, treeSev)
        val weedSummary = PollenCategoryDetail("Weed Pollen", "Weed", weedMax, weedLevel, weedSev)

        val species = listOf(
            PollenCategoryDetail("Grass", "Grass", grass, levelFromGrains(grass, 100.0).first, levelFromGrains(grass, 100.0).second),
            PollenCategoryDetail("Birch", "Tree", birch, levelFromGrains(birch, 120.0).first, levelFromGrains(birch, 120.0).second),
            PollenCategoryDetail("Alder", "Tree", alder, levelFromGrains(alder, 100.0).first, levelFromGrains(alder, 100.0).second),
            PollenCategoryDetail("Olive", "Tree", olive, levelFromGrains(olive, 120.0).first, levelFromGrains(olive, 120.0).second),
            PollenCategoryDetail("Mugwort", "Weed", mugwort, levelFromGrains(mugwort, 60.0).first, levelFromGrains(mugwort, 60.0).second),
            PollenCategoryDetail("Ragweed", "Weed", ragweed, levelFromGrains(ragweed, 50.0).first, levelFromGrains(ragweed, 50.0).second)
        )

        val summaries = listOf(grassSummary, treeSummary, weedSummary)
        val dominant = summaries.maxByOrNull { it.levelOutOf5 } ?: grassSummary

        val reason = if (!hasAnyData) {
            "Regional CAMS pollen forecasts are currently unavailable for this location or out of season."
        } else null

        return PollenData(
            cityName = cityName,
            isAvailable = hasAnyData,
            overallIndexOutOf5 = dominant.levelOutOf5,
            dominantCategoryLabel = dominant.name,
            overallSeverityLabel = dominant.severityLabel,
            grassSummary = grassSummary,
            treeSummary = treeSummary,
            weedSummary = weedSummary,
            speciesDetails = species,
            unavailableReason = reason,
            fetchedAtMillis = fetchedAtMillis
        )
    }

    fun buildOutfitRecommendation(forecast: WeatherForecastData): OutfitRecommendation {
        val feelsLike = forecast.apparentTemperatureC
        val wind = forecast.windSpeedKmh
        val precipProb = forecast.precipitationProbabilityPercent
        val isRaining = forecast.rainMm > 0.2 || precipProb >= 55
        val isSnowing = forecast.snowfallCm > 0.1 || (forecast.weatherCode in listOf(71, 73, 75, 77, 85, 86))

        return when {
            feelsLike <= 2.0 -> OutfitRecommendation(
                feelsLikeC = feelsLike,
                visualType = if (isSnowing || feelsLike <= -6.0) GarmentVisualType.HEAVY_PARKA else GarmentVisualType.TURTLENECK_SWEATER,
                topSummary = "Thick cold-resistant polo neck",
                topLength = "Long",
                topThickness = "Heavy",
                fabricBadges = listOf(
                    FabricBadge("wool", "Merino Wool", "Insulating natural wool traps body heat even when damp."),
                    FabricBadge("knit", "Dense Knit", "Tight rib-knit construction blocks cold drafts."),
                    FabricBadge("thermal", "Thermal Layer", "Pair with a breathable thermal base layer underneath.")
                ),
                outerwearStatus = "Recommended",
                outerwearThickness = "Heavy",
                advisoryNote = if (wind >= 22.0) {
                    "Wind chill drops perceived warmth—add a windproof insulated coat and scarf."
                } else {
                    "Sub-freezing feels-like temperature—insulated outerwear and warm footwear advised."
                }
            )
            feelsLike <= 11.0 -> OutfitRecommendation(
                feelsLikeC = feelsLike,
                visualType = if (isRaining) GarmentVisualType.RAIN_SHELL else GarmentVisualType.LIGHT_JACKET,
                topSummary = "Midweight knit sweater or fleece",
                topLength = "Standard",
                topThickness = "Medium",
                fabricBadges = listOf(
                    FabricBadge("cotton", "Brushed Cotton", "Soft midweight fleece or cotton holds steady warmth."),
                    FabricBadge("shell", "Weather Shell", "Wind-resistant outer weave shields against cool gusts."),
                    FabricBadge("breathable", "Breathable", "Allows moisture to escape during brisk walking.")
                ),
                outerwearStatus = if (isRaining) "Waterproof Shell" else "Recommended",
                outerwearThickness = "Medium",
                advisoryNote = if (isRaining) {
                    "High rain probability—wear a hooded water-resistant jacket."
                } else {
                    "Crisp cool air—layered jacket over a midweight top works best."
                }
            )
            feelsLike <= 19.0 -> OutfitRecommendation(
                feelsLikeC = feelsLike,
                visualType = if (isRaining) GarmentVisualType.RAIN_SHELL else GarmentVisualType.LONG_SLEEVE_SHIRT,
                topSummary = "Breathable long-sleeve shirt",
                topLength = "Standard",
                topThickness = "Light–Medium",
                fabricBadges = listOf(
                    FabricBadge("cotton", "Combed Cotton", "Comfortable all-day wear for mild temperatures."),
                    FabricBadge("linen", "Light Twill", "Balanced airflow without feeling chilly in shade.")
                ),
                outerwearStatus = if (isRaining || wind >= 20.0) "Light Layer" else "Optional",
                outerwearThickness = "Light",
                advisoryNote = if (isRaining) {
                    "Pack a compact rain shell for passing showers."
                } else {
                    "Mild conditions—a light overshirt or windbreaker is plenty."
                }
            )
            else -> OutfitRecommendation(
                feelsLikeC = feelsLike,
                visualType = GarmentVisualType.LIGHT_TEE,
                topSummary = "Lightweight breathable tee",
                topLength = "Standard",
                topThickness = "Light",
                fabricBadges = listOf(
                    FabricBadge("linen", "Linen / Cotton", "High-airflow weave keeps skin cool in warm air."),
                    FabricBadge("uv", "Sun Safe", if (forecast.uvIndex >= 5.0) "Elevated UV—sunglasses and SPF recommended." else "Low UV exposure.")
                ),
                outerwearStatus = if (isRaining) "Light Rain Shell" else "Not needed",
                outerwearThickness = "None",
                advisoryNote = if (forecast.uvIndex >= 6.0) {
                    "High UV index—seek shade midday and wear breathable light fabrics."
                } else {
                    "Warm conditions—single breathable layer keeps you comfortable."
                }
            )
        }
    }

    fun buildWeatherAlerts(
        forecast: WeatherForecastData,
        airQuality: AirQualityData?
    ): List<WeatherAlertItem> {
        val alerts = mutableListOf<WeatherAlertItem>()

        if (forecast.temperatureC <= 0.0 || forecast.apparentTemperatureC <= -3.0) {
            alerts += WeatherAlertItem(
                id = "freeze",
                title = "Sub-Freezing Temperatures",
                severity = if (forecast.apparentTemperatureC <= -10.0) AlertSeverityLevel.WARNING else AlertSeverityLevel.ADVISORY,
                metricBadge = "${forecast.temperatureC.roundToInt()}°C",
                description = "Surface temperatures at or below freezing may create black ice on roads and walkways.",
                guidance = "Wear insulated layers and allow extra braking distance.",
                timeWindow = "Active now"
            )
        }

        if (forecast.windGustsKmh >= 45.0 || forecast.windSpeedKmh >= 32.0) {
            alerts += WeatherAlertItem(
                id = "wind",
                title = "Strong Wind Gusts",
                severity = if (forecast.windGustsKmh >= 65.0) AlertSeverityLevel.WARNING else AlertSeverityLevel.WATCH,
                metricBadge = "${forecast.windGustsKmh.roundToInt()} km/h",
                description = "Elevated wind speeds and gusts may affect exposed routes and high-profile vehicles.",
                guidance = "Secure loose outdoor items and add a windproof outer layer.",
                timeWindow = "Next 12 hours"
            )
        }

        val maxPrecipProb = forecast.hourly.take(12).maxOfOrNull { it.precipitationProbability } ?: forecast.precipitationProbabilityPercent
        val totalNext24Precip = forecast.hourly.sumOf { it.precipitationMm }
        if (totalNext24Precip >= 10.0 || forecast.weatherCode in listOf(65, 67, 75, 82, 95, 96, 99)) {
            alerts += WeatherAlertItem(
                id = "precip",
                title = if (forecast.weatherCode in listOf(95, 96, 99)) "Thunderstorm Risk" else "Heavy Precipitation",
                severity = AlertSeverityLevel.WARNING,
                metricBadge = "${String.format(Locale.US, "%.1f", totalNext24Precip)} mm",
                description = "Significant rainfall or storm activity expected in the upcoming 24-hour window ($maxPrecipProb% peak chance).",
                guidance = "Carry waterproof gear and monitor Radar Maps for approaching bands.",
                timeWindow = "Next 24 hours"
            )
        }

        if (forecast.visibilityMeters < 1500.0 || forecast.weatherCode in listOf(45, 48)) {
            alerts += WeatherAlertItem(
                id = "fog",
                title = "Low Visibility / Fog",
                severity = AlertSeverityLevel.ADVISORY,
                metricBadge = "${(forecast.visibilityMeters / 1000.0).let { String.format(Locale.US, "%.1f", it) }} km",
                description = "Dense mist or fog reduces horizontal visibility across low-lying areas.",
                guidance = "Use low-beam headlights and watch for sudden visibility drops.",
                timeWindow = "Active now"
            )
        }

        if (forecast.uvIndex >= 6.0) {
            alerts += WeatherAlertItem(
                id = "uv",
                title = "High UV Exposure",
                severity = if (forecast.uvIndex >= 8.0) AlertSeverityLevel.WARNING else AlertSeverityLevel.ADVISORY,
                metricBadge = "UV ${forecast.uvIndex.roundToInt()}",
                description = "Peak solar radiation can cause skin damage in under 30 minutes without protection.",
                guidance = "Apply SPF 30+ sunscreen and wear UV-blocking sunglasses.",
                timeWindow = "Midday hours"
            )
        }

        if (airQuality != null && airQuality.aqiScore >= 60) {
            alerts += WeatherAlertItem(
                id = "aqi",
                title = "Elevated Air Pollution",
                severity = if (airQuality.aqiScore >= 85) AlertSeverityLevel.WARNING else AlertSeverityLevel.WATCH,
                metricBadge = "AQI ${airQuality.aqiScore}",
                description = "${airQuality.dominantPollutantName} concentrations are above optimal thresholds.",
                guidance = "Sensitive groups should limit prolonged strenuous outdoor exertion.",
                timeWindow = "Active now"
            )
        }

        return alerts
    }

    fun toRadarMapsData(dto: RainViewerMapsResponse, fetchedAtMillis: Long): RadarMapsData {
        val past = dto.radar?.past.orEmpty().map {
            RadarFrame(timestampEpochSec = it.time, path = it.path, isNowcast = false)
        }
        val nowcast = dto.radar?.nowcast.orEmpty().map {
            RadarFrame(timestampEpochSec = it.time, path = it.path, isNowcast = true)
        }
        val sat = dto.satellite?.infrared.orEmpty().map {
            RadarFrame(timestampEpochSec = it.time, path = it.path, isNowcast = false)
        }
        return RadarMapsData(
            host = dto.host.ifBlank { "https://tilecache.rainviewer.com" },
            radarFrames = past + nowcast,
            satelliteFrames = sat,
            fetchedAtMillis = fetchedAtMillis
        )
    }

    fun formatEpochTimeShort(epochSeconds: Long, timeZoneId: String): String {
        val fmt = SimpleDateFormat("HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone(timeZoneId)
        }
        return fmt.format(Date(epochSeconds * 1000L))
    }

    private fun formatObservedDateLabel(isoTime: String): String {
        if (isoTime.length < 10) return "NOW"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(isoTime.take(10)) ?: return "NOW"
            val formatter = SimpleDateFormat("EEE, MMM d", Locale.ENGLISH)
            "${formatter.format(date)} NOW"
        } catch (_: Exception) {
            "NOW"
        }
    }

    private fun formatDayLabel(isoDate: String, isToday: Boolean): String {
        if (isToday) return "Today"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(isoDate) ?: return isoDate
            SimpleDateFormat("EEE", Locale.ENGLISH).format(date)
        } catch (_: Exception) {
            isoDate
        }
    }
}
