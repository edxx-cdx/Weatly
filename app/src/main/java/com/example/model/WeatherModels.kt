package com.example.model

enum class TemperatureUnit(val symbol: String, val label: String) {
    CELSIUS("°C", "Celsius (°C)"),
    FAHRENHEIT("°F", "Fahrenheit (°F)")
}

enum class WindSpeedUnit(val symbol: String, val label: String) {
    KMH("km/h", "Kilometers per hour (km/h)"),
    MPH("mph", "Miles per hour (mph)"),
    MS("m/s", "Meters per second (m/s)")
}

enum class RefreshInterval(val minutes: Int, val label: String) {
    MIN_15(15, "Every 15 minutes"),
    MIN_30(30, "Every 30 minutes"),
    HOUR_1(60, "Every hour"),
    MANUAL(0, "Manual only")
}

data class SavedCity(
    val id: String,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentGps: Boolean = false,
    val isSelected: Boolean = false
)

data class HourlyForecastItem(
    val timeIso: String,
    val hourLabel: String,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val precipitationProbability: Int,
    val precipitationMm: Double,
    val weatherCode: Int,
    val cloudCover: Int,
    val uvIndex: Double,
    val windSpeedKmh: Double
)

data class DailyForecastItem(
    val dateIso: String,
    val dayLabel: String,
    val weatherCode: Int,
    val minTempC: Double,
    val maxTempC: Double,
    val precipitationProbabilityMax: Int,
    val precipitationSumMm: Double,
    val uvIndexMax: Double,
    val windSpeedMaxKmh: Double,
    val sunriseIso: String?,
    val sunsetIso: String?
)

data class WeatherForecastData(
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val observedLabel: String,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val humidityPercent: Int,
    val precipitationProbabilityPercent: Int,
    val precipitationMm: Double,
    val rainMm: Double,
    val snowfallCm: Double,
    val cloudCoverPercent: Int,
    val uvIndex: Double,
    val windSpeedKmh: Double,
    val windGustsKmh: Double,
    val windDirectionDeg: Int,
    val pressureHpa: Double,
    val visibilityMeters: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val conditionSummary: String,
    val hourly: List<HourlyForecastItem>,
    val daily: List<DailyForecastItem>,
    val fetchedAtMillis: Long
)

enum class AqiSeverity(val label: String) {
    GOOD("Good air quality"),
    FAIR("Fair air quality"),
    MODERATE("Moderate air quality"),
    POOR("Low air quality"),
    VERY_POOR("Very poor air quality"),
    HAZARDOUS("Hazardous air quality")
}

data class PollutantReading(
    val symbol: String,
    val fullName: String,
    val rawUgM3: Double,
    val formattedValue: String,
    val unitLabel: String,
    val normalizedLevel: Float // 0f..1f for vertical bar fill
)

data class AirQualityData(
    val cityName: String,
    val aqiScore: Int,
    val usAqi: Int?,
    val severity: AqiSeverity,
    val spectrumFraction: Float, // 0f..1f along green->yellow->orange->red->purple
    val dominantPollutantName: String,
    val coReading: PollutantReading,
    val no2Reading: PollutantReading,
    val o3Reading: PollutantReading,
    val pm10Reading: PollutantReading,
    val pm25Reading: PollutantReading,
    val so2Reading: PollutantReading,
    val fetchedAtMillis: Long
)

enum class PollenSeverity(val levelIndex: Int, val label: String) {
    NONE(0, "None"),
    LOW(1, "Low"),
    MODERATE(2, "Moderate"),
    HIGH(3, "High"),
    VERY_HIGH(4, "Very High"),
    EXTREME(5, "Extreme")
}

data class PollenCategoryDetail(
    val name: String,
    val group: String, // Grass, Tree, Weed
    val grainsPerCubicMeter: Double?,
    val levelOutOf5: Int,
    val severityLabel: String
)

data class PollenData(
    val cityName: String,
    val isAvailable: Boolean,
    val overallIndexOutOf5: Int,
    val dominantCategoryLabel: String, // e.g., "Weed Pollen"
    val overallSeverityLabel: String, // e.g., "Low"
    val grassSummary: PollenCategoryDetail,
    val treeSummary: PollenCategoryDetail,
    val weedSummary: PollenCategoryDetail,
    val speciesDetails: List<PollenCategoryDetail>,
    val unavailableReason: String? = null,
    val fetchedAtMillis: Long
)

enum class GarmentVisualType {
    TURTLENECK_SWEATER,
    HEAVY_PARKA,
    RAIN_SHELL,
    LIGHT_JACKET,
    LONG_SLEEVE_SHIRT,
    LIGHT_TEE
}

data class FabricBadge(
    val id: String,
    val title: String,
    val description: String
)

data class OutfitRecommendation(
    val feelsLikeC: Double,
    val visualType: GarmentVisualType,
    val topSummary: String,
    val topLength: String,
    val topThickness: String,
    val fabricBadges: List<FabricBadge>,
    val outerwearStatus: String,
    val outerwearThickness: String,
    val advisoryNote: String
)

enum class AlertSeverityLevel(val label: String) {
    ADVISORY("Advisory"),
    WATCH("Watch"),
    WARNING("Warning")
}

data class WeatherAlertItem(
    val id: String,
    val title: String,
    val severity: AlertSeverityLevel,
    val metricBadge: String,
    val description: String,
    val guidance: String,
    val timeWindow: String
)

data class RadarFrame(
    val timestampEpochSec: Long,
    val path: String,
    val isNowcast: Boolean
)

data class RadarMapsData(
    val host: String,
    val radarFrames: List<RadarFrame>,
    val satelliteFrames: List<RadarFrame>,
    val fetchedAtMillis: Long
)

enum class RadarLayerMode(val label: String) {
    RADAR("Radar"),
    PRECIPITATION("Precip"),
    WIND("Wind"),
    TEMPERATURE("Temp"),
    CLOUDS("Clouds")
}
