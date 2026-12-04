package com.example.data.repository

import com.example.data.api.NetworkModule
import com.example.data.local.RadarCacheEntity
import com.example.data.local.SavedCityEntity
import com.example.data.local.WeatherCacheEntity
import com.example.data.local.WeatlyDao
import com.example.model.AirQualityData
import com.example.model.GeocodingResultDto
import com.example.model.OpenMeteoAirQualityResponse
import com.example.model.OpenMeteoForecastResponse
import com.example.model.PollenData
import com.example.model.RadarMapsData
import com.example.model.RainViewerMapsResponse
import com.example.model.SavedCity
import com.example.model.WeatherForecastData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class CachedCityWeather(
    val forecast: WeatherForecastData?,
    val airQuality: AirQualityData?,
    val pollen: PollenData?
)

class WeatherRepository(private val dao: WeatlyDao) {

    private val forecastAdapter = NetworkModule.moshi.adapter(OpenMeteoForecastResponse::class.java)
    private val airQualityAdapter = NetworkModule.moshi.adapter(OpenMeteoAirQualityResponse::class.java)
    private val radarAdapter = NetworkModule.moshi.adapter(RainViewerMapsResponse::class.java)

    val savedCitiesFlow: Flow<List<SavedCity>> = dao.observeSavedCities().map { list ->
        list.map {
            SavedCity(
                id = it.id,
                name = it.name,
                region = it.region,
                country = it.country,
                latitude = it.latitude,
                longitude = it.longitude,
                isCurrentGps = it.isCurrentGps,
                isSelected = it.isSelected
            )
        }
    }

    val selectedCityFlow: Flow<SavedCity?> = dao.observeSelectedCity().map { entity ->
        entity?.let {
            SavedCity(
                id = it.id,
                name = it.name,
                region = it.region,
                country = it.country,
                latitude = it.latitude,
                longitude = it.longitude,
                isCurrentGps = it.isCurrentGps,
                isSelected = it.isSelected
            )
        }
    }

    fun observeCachedWeather(cityId: String): Flow<CachedCityWeather> =
        dao.observeWeatherCache(cityId).map { entity ->
            if (entity == null) {
                CachedCityWeather(null, null, null)
            } else {
                val forecast = entity.forecastJson?.let { json ->
                    runCatching { forecastAdapter.fromJson(json) }.getOrNull()
                        ?.let { WeatherMappers.toForecastData(entity.cityName, it, entity.forecastFetchedAtMillis) }
                }
                val aqDto = entity.airQualityJson?.let { json ->
                    runCatching { airQualityAdapter.fromJson(json) }.getOrNull()
                }
                val airQuality = aqDto?.let {
                    WeatherMappers.toAirQualityData(entity.cityName, it, entity.airQualityFetchedAtMillis)
                }
                val pollen = aqDto?.let {
                    WeatherMappers.toPollenData(entity.cityName, it, entity.airQualityFetchedAtMillis)
                }
                CachedCityWeather(forecast, airQuality, pollen)
            }
        }

    fun observeCachedRadar(): Flow<RadarMapsData?> =
        dao.observeRadarCache().map { entity ->
            entity?.let {
                runCatching { radarAdapter.fromJson(it.radarJson) }.getOrNull()
                    ?.let { dto -> WeatherMappers.toRadarMapsData(dto, it.fetchedAtMillis) }
            }
        }

    suspend fun ensureDefaultCityIfEmpty() = withContext(Dispatchers.IO) {
        val existing = dao.getSavedCitiesOnce()
        if (existing.isEmpty()) {
            dao.upsertCity(
                SavedCityEntity(
                    id = "sibiu_ro",
                    name = "Sibiu",
                    region = "Sibiu",
                    country = "Romania",
                    latitude = 45.7983,
                    longitude = 24.1256,
                    isCurrentGps = false,
                    isSelected = true,
                    sortOrder = 0
                )
            )
        } else if (existing.none { it.isSelected }) {
            dao.selectCity(existing.first().id)
        }
    }

    suspend fun selectCity(cityId: String) = withContext(Dispatchers.IO) {
        dao.selectCity(cityId)
    }

    suspend fun saveAndSelectGpsCity(
        name: String,
        region: String,
        country: String,
        latitude: Double,
        longitude: Double
    ): SavedCity = withContext(Dispatchers.IO) {
        val gpsId = "gps_current"
        val entity = SavedCityEntity(
            id = gpsId,
            name = name,
            region = region,
            country = country,
            latitude = latitude,
            longitude = longitude,
            isCurrentGps = true,
            isSelected = true,
            sortOrder = -1
        )
        dao.clearSelectedCity()
        dao.upsertCity(entity)
        SavedCity(
            id = entity.id,
            name = entity.name,
            region = entity.region,
            country = entity.country,
            latitude = entity.latitude,
            longitude = entity.longitude,
            isCurrentGps = true,
            isSelected = true
        )
    }

    suspend fun addAndSelectCity(result: GeocodingResultDto): SavedCity = withContext(Dispatchers.IO) {
        val id = "city_${result.id}_${result.name.lowercase().replace(" ", "_")}"
        val entity = SavedCityEntity(
            id = id,
            name = result.name,
            region = result.admin1.orEmpty(),
            country = result.country.orEmpty(),
            latitude = result.latitude,
            longitude = result.longitude,
            isCurrentGps = false,
            isSelected = true,
            sortOrder = 1
        )
        dao.clearSelectedCity()
        dao.upsertCity(entity)
        SavedCity(
            id = entity.id,
            name = entity.name,
            region = entity.region,
            country = entity.country,
            latitude = entity.latitude,
            longitude = entity.longitude,
            isCurrentGps = false,
            isSelected = true
        )
    }

    suspend fun removeCity(cityId: String) = withContext(Dispatchers.IO) {
        val cities = dao.getSavedCitiesOnce()
        if (cities.size <= 1) return@withContext
        val removingSelected = cities.firstOrNull { it.id == cityId }?.isSelected == true
        dao.deleteCityById(cityId)
        dao.deleteWeatherCache(cityId)
        if (removingSelected) {
            val remaining = dao.getSavedCitiesOnce()
            remaining.firstOrNull()?.let { dao.selectCity(it.id) }
        }
    }

    suspend fun searchCities(query: String): Result<List<GeocodingResultDto>> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (query.trim().length < 2) emptyList()
                else NetworkModule.geocodingApi.searchCities(name = query.trim()).results.orEmpty()
            }
        }

    suspend fun refreshCityWeatherIfNeeded(
        city: SavedCity,
        minIntervalMinutes: Int,
        force: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val existing = dao.getWeatherCacheOnce(city.id)
            val now = System.currentTimeMillis()
            val ttlMillis = minIntervalMinutes.coerceAtLeast(5) * 60_000L

            val isFresh = existing != null &&
                existing.forecastJson != null &&
                existing.airQualityJson != null &&
                (now - existing.forecastFetchedAtMillis) < ttlMillis

            if (!force && isFresh) return@runCatching

            coroutineScope {
                val forecastDeferred = async {
                    NetworkModule.forecastApi.getForecast(
                        latitude = city.latitude,
                        longitude = city.longitude
                    )
                }
                val aqDeferred = async {
                    runCatching {
                        NetworkModule.airQualityApi.getAirQuality(
                            latitude = city.latitude,
                            longitude = city.longitude
                        )
                    }.getOrNull()
                }

                val forecastDto = forecastDeferred.await()
                val aqDto = aqDeferred.await()

                val forecastJson = forecastAdapter.toJson(forecastDto)
                val aqJson = aqDto?.let { airQualityAdapter.toJson(it) } ?: existing?.airQualityJson
                val aqTimestamp = if (aqDto != null) now else (existing?.airQualityFetchedAtMillis ?: 0L)

                dao.upsertWeatherCache(
                    WeatherCacheEntity(
                        cityId = city.id,
                        cityName = city.name,
                        forecastJson = forecastJson,
                        airQualityJson = aqJson,
                        forecastFetchedAtMillis = now,
                        airQualityFetchedAtMillis = aqTimestamp
                    )
                )
            }
        }
    }

    suspend fun refreshRadarMapsIfNeeded(force: Boolean = false): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val existing = dao.getRadarCacheOnce()
                val now = System.currentTimeMillis()
                // Cache RainViewer metadata for 5 minutes to stay respectful of free tier
                if (!force && existing != null && (now - existing.fetchedAtMillis) < 5 * 60_000L) {
                    return@runCatching
                }
                val dto = NetworkModule.rainViewerApi.getWeatherMaps()
                dao.upsertRadarCache(
                    RadarCacheEntity(
                        id = "latest",
                        radarJson = radarAdapter.toJson(dto),
                        fetchedAtMillis = now
                    )
                )
            }
        }
}
