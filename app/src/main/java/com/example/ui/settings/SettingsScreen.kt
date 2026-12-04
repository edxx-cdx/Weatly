package com.example.ui.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.UserSettings
import com.example.model.GeocodingResultDto
import com.example.model.RefreshInterval
import com.example.model.SavedCity
import com.example.model.TemperatureUnit
import com.example.model.WindSpeedUnit
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyHairline
import com.example.ui.theme.WeatlySurface
import com.example.ui.theme.WeatlySurfaceElevated
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTextTertiary

@Composable
fun SettingsScreen(
    settings: UserSettings,
    savedCities: List<SavedCity>,
    searchQuery: String,
    searchResults: List<GeocodingResultDto>,
    isSearching: Boolean,
    isLocatingGps: Boolean,
    locationFeedback: String?,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit,
    onWindSpeedUnitChange: (WindSpeedUnit) -> Unit,
    onRefreshIntervalChange: (RefreshInterval) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddCity: (GeocodingResultDto) -> Unit,
    onSelectCity: (String) -> Unit,
    onRemoveCity: (String) -> Unit,
    onUseCurrentGps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUseCurrentGps()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WeatlyBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = WeatlyTextPrimary
            )

            // Locations Manager
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(WeatlySurface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Locations",
                        style = MaterialTheme.typography.titleMedium,
                        color = WeatlyTextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(WeatlySurfaceElevated)
                            .clickable {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("use_gps_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isLocatingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = WeatlyTextPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = stringResource(R.string.cd_current_location),
                                tint = WeatlyTextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Use GPS",
                            style = MaterialTheme.typography.labelLarge,
                            color = WeatlyTextPrimary
                        )
                    }
                }

                if (!locationFeedback.isNullOrBlank()) {
                    Text(
                        text = locationFeedback,
                        style = MaterialTheme.typography.labelSmall,
                        color = WeatlyTextSecondary
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search city (e.g., Sibiu, Tokyo, Paris)",
                            color = WeatlyTextTertiary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.cd_search_location),
                            tint = WeatlyTextSecondary
                        )
                    },
                    trailingIcon = {
                        if (isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = WeatlyTextPrimary
                            )
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WeatlyTextPrimary,
                        unfocusedBorderColor = WeatlyHairline,
                        focusedTextColor = WeatlyTextPrimary,
                        unfocusedTextColor = WeatlyTextPrimary,
                        cursorColor = WeatlyTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("city_search_input")
                )

                if (searchResults.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(WeatlyBackground),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        searchResults.take(5).forEach { result ->
                            val subtitle = listOfNotNull(result.admin1, result.country)
                                .filter { it.isNotBlank() }
                                .joinToString(", ")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAddCity(result) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("search_result_${result.id}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = result.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = WeatlyTextPrimary
                                    )
                                    if (subtitle.isNotBlank()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WeatlyTextSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = "Add",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WeatlyTextSecondary
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = WeatlyHairline)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    savedCities.forEach { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .background(if (city.isSelected) WeatlySurfaceElevated else WeatlySurface)
                                .clickable { onSelectCity(city.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("saved_city_${city.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (city.isCurrentGps) {
                                        Icon(
                                            imageVector = Icons.Outlined.MyLocation,
                                            contentDescription = null,
                                            tint = WeatlyTextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = WeatlyTextPrimary
                                    )
                                }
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (city.isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "Selected",
                                        tint = WeatlyTextPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (savedCities.size > 1) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = { onRemoveCity(city.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Remove ${city.name}",
                                            tint = WeatlyTextTertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Units & Refresh
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(WeatlySurface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "Units & Sync",
                    style = MaterialTheme.typography.titleMedium,
                    color = WeatlyTextPrimary
                )

                OptionSelectorGroup(
                    title = "Temperature",
                    options = TemperatureUnit.entries.map { it to it.symbol },
                    selected = settings.temperatureUnit,
                    onSelect = onTemperatureUnitChange
                )

                OptionSelectorGroup(
                    title = "Wind Speed",
                    options = WindSpeedUnit.entries.map { it to it.symbol },
                    selected = settings.windSpeedUnit,
                    onSelect = onWindSpeedUnitChange
                )

                OptionSelectorGroup(
                    title = "Auto Refresh",
                    options = RefreshInterval.entries.map {
                        it to when (it) {
                            RefreshInterval.MIN_15 -> "15m"
                            RefreshInterval.MIN_30 -> "30m"
                            RefreshInterval.HOUR_1 -> "1h"
                            RefreshInterval.MANUAL -> "Manual"
                        }
                    },
                    selected = settings.refreshInterval,
                    onSelect = onRefreshIntervalChange
                )
            }

            // Free API Attribution
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(WeatlySurface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Data Sources & Attribution",
                    style = MaterialTheme.typography.titleMedium,
                    color = WeatlyTextPrimary
                )
                AttributionLinkRow(
                    title = "Open-Meteo",
                    subtitle = "Weather, Air Quality, Pollen & Geocoding (CC BY 4.0)",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/")))
                    }
                )
                HorizontalDivider(color = WeatlyHairline)
                AttributionLinkRow(
                    title = "RainViewer",
                    subtitle = "Public animated weather radar & infrared satellite tiles",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.rainviewer.com/")))
                    }
                )
                HorizontalDivider(color = WeatlyHairline)
                AttributionLinkRow(
                    title = "CARTO Basemaps",
                    subtitle = "Dark Matter vector/raster map tiles (OpenStreetMap ODbL)",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://carto.com/attributions")))
                    }
                )
            }

            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}

@Composable
private fun <T> OptionSelectorGroup(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = WeatlyTextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) WeatlyTextPrimary else WeatlyBackground)
                        .clickable { onSelect(value) }
                        .minimumInteractiveComponentSize()
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) WeatlyBackground else WeatlyTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AttributionLinkRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = WeatlyTextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = WeatlyTextSecondary)
        }
        Icon(
            imageVector = Icons.Outlined.OpenInNew,
            contentDescription = "Open $title",
            tint = WeatlyTextSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}
