package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.RefreshInterval
import com.example.model.TemperatureUnit
import com.example.model.WindSpeedUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "weatly_settings")

data class UserSettings(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val windSpeedUnit: WindSpeedUnit = WindSpeedUnit.KMH,
    val refreshInterval: RefreshInterval = RefreshInterval.MIN_30
)

class SettingsPreferences(private val context: Context) {

    private object Keys {
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val REFRESH_MINUTES = intPreferencesKey("refresh_minutes")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        val temp = prefs[Keys.TEMP_UNIT]?.let { name ->
            TemperatureUnit.entries.firstOrNull { it.name == name }
        } ?: TemperatureUnit.CELSIUS

        val wind = prefs[Keys.WIND_UNIT]?.let { name ->
            WindSpeedUnit.entries.firstOrNull { it.name == name }
        } ?: WindSpeedUnit.KMH

        val refresh = prefs[Keys.REFRESH_MINUTES]?.let { mins ->
            RefreshInterval.entries.firstOrNull { it.minutes == mins }
        } ?: RefreshInterval.MIN_30

        UserSettings(
            temperatureUnit = temp,
            windSpeedUnit = wind,
            refreshInterval = refresh
        )
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.settingsDataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    }

    suspend fun setWindSpeedUnit(unit: WindSpeedUnit) {
        context.settingsDataStore.edit { it[Keys.WIND_UNIT] = unit.name }
    }

    suspend fun setRefreshInterval(interval: RefreshInterval) {
        context.settingsDataStore.edit { it[Keys.REFRESH_MINUTES] = interval.minutes }
    }
}
