package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WeatlyDatabase
import com.example.data.location.LocationTracker
import com.example.data.preferences.SettingsPreferences
import com.example.data.preferences.UserSettings
import com.example.data.repository.CachedCityWeather
import com.example.data.repository.WeatherRepository
import com.example.model.AirQualityData
import com.example.model.GeocodingResultDto
import com.example.model.PollenData
import com.example.model.RadarMapsData
import com.example.model.RefreshInterval
import com.example.model.SavedCity
import com.example.model.TemperatureUnit
import com.example.model.WeatherForecastData
import com.example.model.WindSpeedUnit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeatlyUiState(
    val selectedCity: SavedCity? = null,
    val savedCities: List<SavedCity> = emptyList(),
    val forecast: WeatherForecastData? = null,
    val airQuality: AirQualityData? = null,
    val pollen: PollenData? = null,
    val radarData: RadarMapsData? = null,
    val settings: UserSettings = UserSettings(),
    val searchQuery: String = "",
    val searchResults: List<GeocodingResultDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,
    val isLocatingGps: Boolean = false,
    val errorBanner: String? = null,
    val locationFeedback: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class WeatlyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = WeatlyDatabase.getInstance(application)
    private val repository = WeatherRepository(database.weatlyDao())
    private val preferences = SettingsPreferences(application)
    private val locationTracker = LocationTracker(application)

    private val searchQueryFlow = MutableStateFlow("")
    private val searchResultsFlow = MutableStateFlow<List<GeocodingResultDto>>(emptyList())
    private val isLoadingFlow = MutableStateFlow(false)
    private val isSearchingFlow = MutableStateFlow(false)
    private val isLocatingGpsFlow = MutableStateFlow(false)
    private val errorBannerFlow = MutableStateFlow<String?>(null)
    private val locationFeedbackFlow = MutableStateFlow<String?>(null)

    private val selectedCityWeatherFlow = repository.selectedCityFlow
        .flatMapLatest { city ->
            if (city == null) flowOf(CachedCityWeather(null, null, null))
            else repository.observeCachedWeather(city.id)
        }

    private data class CoreFlows(
        val selectedCity: SavedCity?,
        val savedCities: List<SavedCity>,
        val weather: CachedCityWeather,
        val radar: RadarMapsData?,
        val settings: UserSettings
    )

    private val coreFlow = combine(
        repository.selectedCityFlow,
        repository.savedCitiesFlow,
        selectedCityWeatherFlow,
        repository.observeCachedRadar(),
        preferences.settingsFlow
    ) { selected, saved, weather, radar, settings ->
        CoreFlows(selected, saved, weather, radar, settings)
    }

    private data class UiFlags(
        val query: String,
        val results: List<GeocodingResultDto>,
        val isLoading: Boolean,
        val isSearching: Boolean,
        val isLocatingGps: Boolean,
        val errorBanner: String?,
        val locationFeedback: String?
    )

    private val flagsFlow = combine(
        searchQueryFlow,
        searchResultsFlow,
        isLoadingFlow,
        isSearchingFlow,
        isLocatingGpsFlow
    ) { query, results, loading, searching, locating ->
        UiFlags(query, results, loading, searching, locating, null, null)
    }.combine(errorBannerFlow) { flags, err ->
        flags.copy(errorBanner = err)
    }.combine(locationFeedbackFlow) { flags, feedback ->
        flags.copy(locationFeedback = feedback)
    }

    val uiState: StateFlow<WeatlyUiState> = combine(coreFlow, flagsFlow) { core, flags ->
        WeatlyUiState(
            selectedCity = core.selectedCity,
            savedCities = core.savedCities,
            forecast = core.weather.forecast,
            airQuality = core.weather.airQuality,
            pollen = core.weather.pollen,
            radarData = core.radar,
            settings = core.settings,
            searchQuery = flags.query,
            searchResults = flags.results,
            isLoading = flags.isLoading,
            isSearching = flags.isSearching,
            isLocatingGps = flags.isLocatingGps,
            errorBanner = flags.errorBanner,
            locationFeedback = flags.locationFeedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeatlyUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultCityIfEmpty()
            repository.refreshRadarMapsIfNeeded(force = false)
        }

        combine(
            repository.selectedCityFlow.distinctUntilChanged { a, b -> a?.id == b?.id },
            preferences.settingsFlow
        ) { city, settings -> city to settings }
            .onEach { (city, settings) ->
                if (city != null) {
                    val ttl = if (settings.refreshInterval == RefreshInterval.MANUAL) 1440 else settings.refreshInterval.minutes
                    refreshWeather(city, ttlMinutes = ttl, force = false)
                }
            }
            .launchIn(viewModelScope)

        searchQueryFlow
            .debounce(320L)
            .distinctUntilChanged()
            .onEach { q ->
                if (q.trim().length < 2) {
                    searchResultsFlow.value = emptyList()
                    isSearchingFlow.value = false
                } else {
                    isSearchingFlow.value = true
                    val res = repository.searchCities(q)
                    searchResultsFlow.value = res.getOrDefault(emptyList())
                    isSearchingFlow.value = false
                }
            }
            .launchIn(viewModelScope)
    }

    private fun refreshWeather(city: SavedCity, ttlMinutes: Int, force: Boolean) {
        viewModelScope.launch {
            isLoadingFlow.value = true
            errorBannerFlow.value = null
            val result = repository.refreshCityWeatherIfNeeded(city, ttlMinutes, force)
            if (result.isFailure) {
                errorBannerFlow.value = "Showing cached data • Unable to reach Open-Meteo"
            }
            isLoadingFlow.value = false
        }
    }

    fun forceRefreshAll() {
        val city = uiState.value.selectedCity ?: return
        refreshWeather(city, ttlMinutes = 0, force = true)
        refreshRadar(force = true)
    }

    fun refreshRadar(force: Boolean = true) {
        viewModelScope.launch {
            repository.refreshRadarMapsIfNeeded(force = force)
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQueryFlow.value = query
    }

    fun addAndSelectCity(result: GeocodingResultDto) {
        viewModelScope.launch {
            val saved = repository.addAndSelectCity(result)
            searchQueryFlow.value = ""
            searchResultsFlow.value = emptyList()
            locationFeedbackFlow.value = "Switched to ${saved.name}"
            refreshWeather(saved, ttlMinutes = 0, force = true)
        }
    }

    fun selectSavedCity(cityId: String) {
        viewModelScope.launch {
            repository.selectCity(cityId)
        }
    }

    fun removeSavedCity(cityId: String) {
        viewModelScope.launch {
            repository.removeCity(cityId)
        }
    }

    fun useCurrentGpsLocation() {
        viewModelScope.launch {
            isLocatingGpsFlow.value = true
            locationFeedbackFlow.value = null
            val resolved = locationTracker.getCurrentLocation()
            if (resolved != null) {
                val saved = repository.saveAndSelectGpsCity(
                    name = resolved.cityName,
                    region = resolved.region,
                    country = resolved.country,
                    latitude = resolved.latitude,
                    longitude = resolved.longitude
                )
                locationFeedbackFlow.value = "GPS locked: ${saved.name}"
                refreshWeather(saved, ttlMinutes = 0, force = true)
            } else {
                locationFeedbackFlow.value = "Unable to read GPS coordinates on this device."
            }
            isLocatingGpsFlow.value = false
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { preferences.setTemperatureUnit(unit) }
    }

    fun setWindSpeedUnit(unit: WindSpeedUnit) {
        viewModelScope.launch { preferences.setWindSpeedUnit(unit) }
    }

    fun setRefreshInterval(interval: RefreshInterval) {
        viewModelScope.launch { preferences.setRefreshInterval(interval) }
    }

    fun dismissErrorBanner() {
        errorBannerFlow.value = null
    }
}
