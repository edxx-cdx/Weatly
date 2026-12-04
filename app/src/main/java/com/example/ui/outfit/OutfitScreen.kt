package com.example.ui.outfit

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.WeatherMappers
import com.example.model.FabricBadge
import com.example.model.OutfitRecommendation
import com.example.model.TemperatureUnit
import com.example.model.WeatherForecastData
import com.example.ui.components.FabricGlyphIcon
import com.example.ui.components.LocationHeader
import com.example.ui.components.OutfitGarmentIllustration
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyHairline
import com.example.ui.theme.WeatlySurface
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTheme

@Composable
fun OutfitScreen(
    forecast: WeatherForecastData?,
    cityName: String,
    isGpsLocation: Boolean,
    tempUnit: TemperatureUnit,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recommendation: OutfitRecommendation? = remember(forecast) {
        forecast?.let { WeatherMappers.buildOutfitRecommendation(it) }
    }
    var selectedBadge by remember(recommendation) { mutableStateOf<FabricBadge?>(null) }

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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LocationHeader(
                cityName = forecast?.cityName ?: cityName,
                subtitle = null,
                isGpsLocation = isGpsLocation,
                onLocationClick = onLocationClick
            )

            Spacer(modifier = Modifier.height(64.dp))

            if (recommendation != null) {
                OutfitGarmentIllustration(
                    type = recommendation.visualType,
                    modifier = Modifier
                        .size(164.dp)
                        .testTag("outfit_garment_illustration")
                )

                Spacer(modifier = Modifier.height(48.dp))

                Text(
                    text = "${stringResource(R.string.feels_like)} ${WeatherMappers.formatTempValue(recommendation.feelsLikeC, tempUnit)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = WeatlyTextPrimary
                )

                Spacer(modifier = Modifier.height(44.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    SpecRow("Top", recommendation.topSummary)
                    SpecRow("Length", recommendation.topLength)
                    SpecRow("Thickness", recommendation.topThickness)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fabric",
                            style = MaterialTheme.typography.bodyLarge,
                            color = WeatlyTextPrimary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            recommendation.fabricBadges.forEach { badge ->
                                val isActive = selectedBadge?.id == badge.id
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(MaterialTheme.shapes.small)
                                        .background(if (isActive) WeatlySurface else WeatlyBackground)
                                        .clickable {
                                            selectedBadge = if (isActive) null else badge
                                        }
                                        .padding(6.dp)
                                        .testTag("fabric_badge_${badge.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FabricGlyphIcon(
                                        badgeId = badge.id,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedBadge != null) {
                        selectedBadge?.let { badge ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(WeatlySurface)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WeatlyTextPrimary
                                )
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WeatlyTextSecondary
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = WeatlyHairline, thickness = 1.dp)

                    SpecRow("Outerwear", recommendation.outerwearStatus)
                    SpecRow("Thickness", recommendation.outerwearThickness)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = recommendation.advisoryNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WeatlyTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            } else {
                Text(
                    text = "Waiting for temperature telemetry to compute outfit layers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WeatlyTextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = WeatlyTextPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = WeatlyTextPrimary,
            textAlign = TextAlign.End
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF161616)
@Composable
private fun OutfitScreenPreview() {
    WeatlyTheme {
        OutfitScreen(
            forecast = WeatherForecastData(
                cityName = "Sibiu",
                latitude = 45.8,
                longitude = 24.1,
                timezone = "Europe/Bucharest",
                observedLabel = "Fri, Dec 4 NOW",
                temperatureC = -4.0,
                apparentTemperatureC = -2.0,
                humidityPercent = 79,
                precipitationProbabilityPercent = 30,
                precipitationMm = 0.0,
                rainMm = 0.0,
                snowfallCm = 0.0,
                cloudCoverPercent = 98,
                uvIndex = 0.0,
                windSpeedKmh = 11.0,
                windGustsKmh = 19.0,
                windDirectionDeg = 210,
                pressureHpa = 1021.0,
                visibilityMeters = 9000.0,
                weatherCode = 3,
                isDay = true,
                conditionSummary = "Cloudy, overcast conditions",
                hourly = emptyList(),
                daily = emptyList(),
                fetchedAtMillis = 0L
            ),
            cityName = "Sibiu",
            isGpsLocation = false,
            tempUnit = TemperatureUnit.CELSIUS,
            onLocationClick = {}
        )
    }
}
