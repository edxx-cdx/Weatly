package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_cities")
data class SavedCityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentGps: Boolean = false,
    val isSelected: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cityId: String,
    val cityName: String,
    val forecastJson: String? = null,
    val airQualityJson: String? = null,
    val forecastFetchedAtMillis: Long = 0L,
    val airQualityFetchedAtMillis: Long = 0L
)

@Entity(tableName = "radar_cache")
data class RadarCacheEntity(
    @PrimaryKey val id: String = "latest",
    val radarJson: String,
    val fetchedAtMillis: Long
)
