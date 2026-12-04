package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatlyDao {

    @Query("SELECT * FROM saved_cities ORDER BY isCurrentGps DESC, sortOrder ASC, name ASC")
    fun observeSavedCities(): Flow<List<SavedCityEntity>>

    @Query("SELECT * FROM saved_cities ORDER BY isCurrentGps DESC, sortOrder ASC, name ASC")
    suspend fun getSavedCitiesOnce(): List<SavedCityEntity>

    @Query("SELECT * FROM saved_cities WHERE isSelected = 1 LIMIT 1")
    fun observeSelectedCity(): Flow<SavedCityEntity?>

    @Query("SELECT * FROM saved_cities WHERE isSelected = 1 LIMIT 1")
    suspend fun getSelectedCityOnce(): SavedCityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCity(city: SavedCityEntity)

    @Query("UPDATE saved_cities SET isSelected = 0")
    suspend fun clearSelectedCity()

    @Query("UPDATE saved_cities SET isSelected = 1 WHERE id = :cityId")
    suspend fun markCitySelected(cityId: String)

    @Transaction
    suspend fun selectCity(cityId: String) {
        clearSelectedCity()
        markCitySelected(cityId)
    }

    @Query("DELETE FROM saved_cities WHERE id = :cityId")
    suspend fun deleteCityById(cityId: String)

    @Query("SELECT * FROM weather_cache WHERE cityId = :cityId LIMIT 1")
    fun observeWeatherCache(cityId: String): Flow<WeatherCacheEntity?>

    @Query("SELECT * FROM weather_cache WHERE cityId = :cityId LIMIT 1")
    suspend fun getWeatherCacheOnce(cityId: String): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeatherCache(cache: WeatherCacheEntity)

    @Query("DELETE FROM weather_cache WHERE cityId = :cityId")
    suspend fun deleteWeatherCache(cityId: String)

    @Query("SELECT * FROM radar_cache WHERE id = 'latest' LIMIT 1")
    fun observeRadarCache(): Flow<RadarCacheEntity?>

    @Query("SELECT * FROM radar_cache WHERE id = 'latest' LIMIT 1")
    suspend fun getRadarCacheOnce(): RadarCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRadarCache(cache: RadarCacheEntity)
}
