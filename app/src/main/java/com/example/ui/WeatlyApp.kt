package com.example.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.airquality.AirQualityScreen
import com.example.ui.alerts.WeatherAlertsScreen
import com.example.ui.components.BottomMenuTrigger
import com.example.ui.home.ForecastScreen
import com.example.ui.imagery.WeatherImageryScreen
import com.example.ui.menu.MenuScreen
import com.example.ui.menu.WeatlyDestination
import com.example.ui.outfit.OutfitScreen
import com.example.ui.pollen.PollenScreen
import com.example.ui.radar.RadarScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyHairline
import com.example.ui.theme.WeatlySurface
import com.example.ui.theme.WeatlySurfaceElevated
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import kotlinx.coroutines.launch

private val CORE_PAGER_DESTINATIONS = listOf(
    WeatlyDestination.FORECAST,
    WeatlyDestination.AIR_QUALITY,
    WeatlyDestination.POLLEN_INDEX,
    WeatlyDestination.OUTFIT_SUGGESTIONS,
    WeatlyDestination.WEATHER_ALERTS,
    WeatlyDestination.WEATHER_IMAGERY,
    WeatlyDestination.RADAR_MAPS
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatlyApp(
    viewModel: WeatlyViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { CORE_PAGER_DESTINATIONS.size }
    )

    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showLocationSheet by rememberSaveable { mutableStateOf(false) }

    val activeDestination = if (showSettings) {
        WeatlyDestination.SETTINGS
    } else {
        CORE_PAGER_DESTINATIONS.getOrElse(pagerState.currentPage) { WeatlyDestination.FORECAST }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.useCurrentGpsLocation()
            showLocationSheet = false
        }
    }

    if (showSettings && !showMenu) {
        BackHandler {
            showSettings = false
        }
    } else if (!showSettings && !showMenu && pagerState.currentPage != 0) {
        BackHandler {
            scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    val cityName = state.selectedCity?.name ?: "Sibiu"
    val lat = state.selectedCity?.latitude ?: 45.7983
    val lon = state.selectedCity?.longitude ?: 24.1256
    val isGps = state.selectedCity?.isCurrentGps ?: false

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WeatlyBackground)
            .statusBarsPadding()
    ) {
        if (showSettings) {
            SettingsScreen(
                settings = state.settings,
                savedCities = state.savedCities,
                searchQuery = state.searchQuery,
                searchResults = state.searchResults,
                isSearching = state.isSearching,
                isLocatingGps = state.isLocatingGps,
                locationFeedback = state.locationFeedback,
                onTemperatureUnitChange = viewModel::setTemperatureUnit,
                onWindSpeedUnitChange = viewModel::setWindSpeedUnit,
                onRefreshIntervalChange = viewModel::setRefreshInterval,
                onSearchQueryChange = viewModel::onSearchQueryChanged,
                onAddCity = viewModel::addAndSelectCity,
                onSelectCity = viewModel::selectSavedCity,
                onRemoveCity = viewModel::removeSavedCity,
                onUseCurrentGps = viewModel::useCurrentGpsLocation
            )
        } else {
            val radarIndex = CORE_PAGER_DESTINATIONS.indexOf(WeatlyDestination.RADAR_MAPS)
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = pagerState.currentPage != radarIndex,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (CORE_PAGER_DESTINATIONS[page]) {
                    WeatlyDestination.FORECAST -> ForecastScreen(
                        forecast = state.forecast,
                        cityName = cityName,
                        isGpsLocation = isGps,
                        tempUnit = state.settings.temperatureUnit,
                        windUnit = state.settings.windSpeedUnit,
                        isLoading = state.isLoading,
                        onLocationClick = { showLocationSheet = true }
                    )
                    WeatlyDestination.AIR_QUALITY -> AirQualityScreen(
                        airQuality = state.airQuality,
                        cityName = cityName,
                        isGpsLocation = isGps,
                        isLoading = state.isLoading,
                        onLocationClick = { showLocationSheet = true }
                    )
                    WeatlyDestination.POLLEN_INDEX -> PollenScreen(
                        pollen = state.pollen,
                        cityName = cityName,
                        isGpsLocation = isGps,
                        isLoading = state.isLoading,
                        onLocationClick = { showLocationSheet = true }
                    )
                    WeatlyDestination.OUTFIT_SUGGESTIONS -> OutfitScreen(
                        forecast = state.forecast,
                        cityName = cityName,
                        isGpsLocation = isGps,
                        tempUnit = state.settings.temperatureUnit,
                        onLocationClick = { showLocationSheet = true }
                    )
                    WeatlyDestination.WEATHER_ALERTS -> WeatherAlertsScreen(
                        forecast = state.forecast,
                        airQuality = state.airQuality,
                        cityName = cityName,
                        isGpsLocation = isGps,
                        onLocationClick = { showLocationSheet = true }
                    )
                    WeatlyDestination.WEATHER_IMAGERY -> WeatherImageryScreen(
                        radarData = state.radarData,
                        forecast = state.forecast,
                        cityName = cityName,
                        latitude = lat,
                        longitude = lon,
                        isGpsLocation = isGps,
                        tempUnit = state.settings.temperatureUnit,
                        onLocationClick = { showLocationSheet = true }
                    )
                    WeatlyDestination.RADAR_MAPS -> RadarScreen(
                        radarData = state.radarData,
                        forecast = state.forecast,
                        cityName = cityName,
                        latitude = lat,
                        longitude = lon,
                        isGpsLocation = isGps,
                        tempUnit = state.settings.temperatureUnit,
                        windUnit = state.settings.windSpeedUnit,
                        onRefreshRadar = { viewModel.refreshRadar(force = true) },
                        onLocationClick = { showLocationSheet = true }
                    )
                    WeatlyDestination.SETTINGS -> Unit
                }
            }
        }

        // Subtle offline/error pill if API fails while showing cached data
        if (!state.errorBanner.isNullOrBlank() && !showMenu) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(WeatlySurfaceElevated)
                    .clickable { viewModel.dismissErrorBanner() }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = state.errorBanner.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = WeatlyTextSecondary
                )
            }
        }

        // Bottom '...' Navigation Trigger & Pager Dots
        if (!showMenu) {
            BottomMenuTrigger(
                onMenuClick = { showMenu = true },
                pageCount = if (showSettings) 0 else CORE_PAGER_DESTINATIONS.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Full-screen Minimalist Vertical Menu Overlay
        AnimatedVisibility(
            visible = showMenu,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            MenuScreen(
                currentDestination = activeDestination,
                onSelectDestination = { dest ->
                    showMenu = false
                    if (dest == WeatlyDestination.SETTINGS) {
                        showSettings = true
                    } else {
                        showSettings = false
                        val idx = CORE_PAGER_DESTINATIONS.indexOf(dest)
                        if (idx >= 0) {
                            scope.launch { pagerState.scrollToPage(idx) }
                        }
                    }
                },
                onDismiss = { showMenu = false }
            )
        }
    }

    if (showLocationSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLocationSheet = false },
            sheetState = sheetState,
            containerColor = WeatlySurface,
            contentColor = WeatlyTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Locations",
                        style = MaterialTheme.typography.titleLarge,
                        color = WeatlyTextPrimary
                    )
                    Row {
                        IconButton(
                            onClick = { viewModel.forceRefreshAll() }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh),
                                tint = WeatlyTextSecondary
                            )
                        }
                        IconButton(
                            onClick = {
                                showLocationSheet = false
                                showSettings = true
                            },
                            modifier = Modifier.testTag("sheet_manage_locations")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.menu_settings),
                                tint = WeatlyTextSecondary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(WeatlySurfaceElevated)
                        .clickable {
                            gpsPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = null,
                        tint = WeatlyTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Use current GPS location",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WeatlyTextPrimary
                    )
                }

                HorizontalDivider(color = WeatlyHairline)

                state.savedCities.forEach { city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable {
                                viewModel.selectSavedCity(city.id)
                                showLocationSheet = false
                            }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = WeatlyTextPrimary
                            )
                            val sub = listOf(city.region, city.country)
                                .filter { it.isNotBlank() }
                                .joinToString(", ")
                            if (sub.isNotBlank()) {
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WeatlyTextSecondary
                                )
                            }
                        }
                        if (city.isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Selected",
                                tint = WeatlyTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
