package com.example.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenMeteoForecastResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String = "UTC",
    @Json(name = "utc_offset_seconds") val utcOffsetSeconds: Int = 0,
    val current: CurrentWeatherDto? = null,
    val hourly: HourlyWeatherDto? = null,
    val daily: DailyWeatherDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    val time: String = "",
    @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
    @Json(name = "is_day") val isDay: Int = 1,
    val precipitation: Double = 0.0,
    val rain: Double = 0.0,
    val snowfall: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0,
    @Json(name = "cloud_cover") val cloudCover: Int = 0,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
    @Json(name = "wind_direction_10m") val windDirection10m: Int = 0,
    @Json(name = "wind_gusts_10m") val windGusts10m: Double = 0.0,
    @Json(name = "surface_pressure") val surfacePressure: Double = 1013.0
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
    val time: List<String> = emptyList(),
    @Json(name = "temperature_2m") val temperature2m: List<Double?> = emptyList(),
    @Json(name = "apparent_temperature") val apparentTemperature: List<Double?> = emptyList(),
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int?> = emptyList(),
    val precipitation: List<Double?> = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
    @Json(name = "cloud_cover") val cloudCover: List<Int?> = emptyList(),
    @Json(name = "uv_index") val uvIndex: List<Double?> = emptyList(),
    @Json(name = "wind_speed_10m") val windSpeed10m: List<Double?> = emptyList(),
    val visibility: List<Double?> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
    val time: List<String> = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
    @Json(name = "temperature_2m_max") val temperature2mMax: List<Double?> = emptyList(),
    @Json(name = "temperature_2m_min") val temperature2mMin: List<Double?> = emptyList(),
    @Json(name = "apparent_temperature_max") val apparentTemperatureMax: List<Double?> = emptyList(),
    @Json(name = "apparent_temperature_min") val apparentTemperatureMin: List<Double?> = emptyList(),
    val sunrise: List<String?> = emptyList(),
    val sunset: List<String?> = emptyList(),
    @Json(name = "uv_index_max") val uvIndexMax: List<Double?> = emptyList(),
    @Json(name = "precipitation_sum") val precipitationSum: List<Double?> = emptyList(),
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?> = emptyList(),
    @Json(name = "wind_speed_10m_max") val windSpeed10mMax: List<Double?> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OpenMeteoAirQualityResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String = "UTC",
    val current: CurrentAirQualityDto? = null,
    val hourly: HourlyAirQualityDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentAirQualityDto(
    val time: String = "",
    @Json(name = "european_aqi") val europeanAqi: Int? = null,
    @Json(name = "us_aqi") val usAqi: Int? = null,
    val pm10: Double? = null,
    @Json(name = "pm2_5") val pm25: Double? = null,
    @Json(name = "carbon_monoxide") val carbonMonoxide: Double? = null,
    @Json(name = "nitrogen_dioxide") val nitrogenDioxide: Double? = null,
    @Json(name = "sulphur_dioxide") val sulphurDioxide: Double? = null,
    val ozone: Double? = null,
    @Json(name = "alder_pollen") val alderPollen: Double? = null,
    @Json(name = "birch_pollen") val birchPollen: Double? = null,
    @Json(name = "grass_pollen") val grassPollen: Double? = null,
    @Json(name = "mugwort_pollen") val mugwortPollen: Double? = null,
    @Json(name = "olive_pollen") val olivePollen: Double? = null,
    @Json(name = "ragweed_pollen") val ragweedPollen: Double? = null
)

@JsonClass(generateAdapter = true)
data class HourlyAirQualityDto(
    val time: List<String> = emptyList(),
    @Json(name = "european_aqi") val europeanAqi: List<Int?> = emptyList(),
    @Json(name = "us_aqi") val usAqi: List<Int?> = emptyList(),
    val pm10: List<Double?> = emptyList(),
    @Json(name = "pm2_5") val pm25: List<Double?> = emptyList(),
    @Json(name = "carbon_monoxide") val carbonMonoxide: List<Double?> = emptyList(),
    @Json(name = "nitrogen_dioxide") val nitrogenDioxide: List<Double?> = emptyList(),
    @Json(name = "sulphur_dioxide") val sulphurDioxide: List<Double?> = emptyList(),
    val ozone: List<Double?> = emptyList(),
    @Json(name = "alder_pollen") val alderPollen: List<Double?> = emptyList(),
    @Json(name = "birch_pollen") val birchPollen: List<Double?> = emptyList(),
    @Json(name = "grass_pollen") val grassPollen: List<Double?> = emptyList(),
    @Json(name = "mugwort_pollen") val mugwortPollen: List<Double?> = emptyList(),
    @Json(name = "olive_pollen") val olivePollen: List<Double?> = emptyList(),
    @Json(name = "ragweed_pollen") val ragweedPollen: List<Double?> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    val results: List<GeocodingResultDto>? = null
)

@JsonClass(generateAdapter = true)
data class GeocodingResultDto(
    val id: Long = 0,
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val country: String? = null,
    @Json(name = "country_code") val countryCode: String? = null,
    val admin1: String? = null,
    val timezone: String? = null
)

@JsonClass(generateAdapter = true)
data class RainViewerMapsResponse(
    val version: String = "2.0",
    val generated: Long = 0L,
    val host: String = "https://tilecache.rainviewer.com",
    val radar: RainViewerRadarDto? = null,
    val satellite: RainViewerSatelliteDto? = null
)

@JsonClass(generateAdapter = true)
data class RainViewerRadarDto(
    val past: List<RainViewerFrameDto> = emptyList(),
    val nowcast: List<RainViewerFrameDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RainViewerSatelliteDto(
    val infrared: List<RainViewerFrameDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RainViewerFrameDto(
    val time: Long = 0L,
    val path: String = ""
)
