package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Umbrella
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.repository.WeatherMappers
import com.example.model.DailyForecastItem
import com.example.model.HourlyForecastItem
import com.example.model.TemperatureUnit
import com.example.model.WeatherForecastData
import com.example.model.WindSpeedUnit
import com.example.ui.components.LocationHeader
import com.example.ui.components.WeatherHeroIllustration
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyHairline
import com.example.ui.theme.WeatlyOutlineArt
import com.example.ui.theme.WeatlySurface
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTextTertiary
import com.example.ui.theme.WeatlyTheme
import kotlin.math.roundToInt

@Composable
fun ForecastScreen(
    forecast: WeatherForecastData?,
    cityName: String,
    isGpsLocation: Boolean,
    tempUnit: TemperatureUnit,
    windUnit: WindSpeedUnit,
    isLoading: Boolean,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showExtendedDaily by rememberSaveable { mutableStateOf(true) }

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
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LocationHeader(
                cityName = forecast?.cityName ?: cityName,
                subtitle = forecast?.observedLabel ?: if (isLoading) "Updating..." else "NOW",
                isGpsLocation = isGpsLocation,
                onLocationClick = onLocationClick
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Asymmetric Hero: Temperature on left, Outline Weather Art on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = forecast?.let { WeatherMappers.formatTempValue(it.temperatureC, tempUnit) } ?: "--°",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Light
                    ),
                    color = WeatlyTextPrimary,
                    modifier = Modifier.testTag("current_temp_text")
                )

                val visualKind = WeatherMappers.weatherVisualKind(
                    code = forecast?.weatherCode ?: 3,
                    isDay = forecast?.isDay ?: true
                )
                WeatherHeroIllustration(
                    visualKind = visualKind,
                    modifier = Modifier.size(164.dp, 132.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = forecast?.conditionSummary ?: if (isLoading) "Fetching latest conditions..." else "Offline cache unavailable",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = WeatlyTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(44.dp))

            // 4-Column Metric Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricColumn(
                    icon = Icons.Outlined.Thermostat,
                    value = forecast?.let { WeatherMappers.formatTempValue(it.apparentTemperatureC, tempUnit) } ?: "--°",
                    label = stringResource(R.string.feels_like),
                    modifier = Modifier.weight(1f)
                )
                MetricColumn(
                    icon = Icons.Outlined.WaterDrop,
                    value = forecast?.let { "${it.humidityPercent}%" } ?: "--%",
                    label = stringResource(R.string.humidity),
                    modifier = Modifier.weight(1f)
                )
                MetricColumn(
                    icon = Icons.Outlined.Umbrella,
                    value = forecast?.let { "${it.precipitationProbabilityPercent}%" } ?: "--%",
                    label = stringResource(R.string.precipitation),
                    modifier = Modifier.weight(1f)
                )
                MetricColumn(
                    icon = Icons.Outlined.Cloud,
                    value = forecast?.let { "${it.cloudCoverPercent}%" } ?: "--%",
                    label = stringResource(R.string.clouds),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(44.dp))

            // Minimal Centered UV Index Block
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.testTag("uv_index_block")
            ) {
                Icon(
                    imageVector = Icons.Outlined.WbSunny,
                    contentDescription = stringResource(R.string.uv_index),
                    tint = WeatlyTextPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .width(84.dp)
                        .height(1.dp)
                        .background(WeatlyTextPrimary.copy(alpha = 0.75f))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = forecast?.uvIndex?.roundToInt()?.toString() ?: "0",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Normal
                    ),
                    color = WeatlyTextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.uv_index),
                    style = MaterialTheme.typography.labelSmall,
                    color = WeatlyTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Subtle horizon dashed arc matching reference aesthetic
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.62f)
                    .height(26.dp)
            ) {
                val path = Path().apply {
                    moveTo(0f, size.height)
                    quadraticTo(size.width / 2f, -size.height * 0.4f, size.width, size.height)
                }
                drawPath(
                    path = path,
                    color = WeatlyHairline,
                    style = Stroke(
                        width = 2.2f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f)
                    )
                )
            }

            if (forecast != null) {
                Spacer(modifier = Modifier.height(28.dp))

                // Hourly Forecast Strip
                SectionHeaderRow(
                    title = stringResource(R.string.hourly_forecast),
                    trailing = WeatherMappers.formatWindSpeed(forecast.windSpeedKmh, windUnit)
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(forecast.hourly.take(18), key = { it.timeIso }) { hour ->
                        HourlyPill(hour = hour, tempUnit = tempUnit)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Expandable 7-Day Forecast Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { showExtendedDaily = !showExtendedDaily }
                        .padding(vertical = 8.dp)
                        .testTag("toggle_daily_forecast"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.daily_forecast),
                        style = MaterialTheme.typography.titleMedium,
                        color = WeatlyTextPrimary
                    )
                    Icon(
                        imageVector = if (showExtendedDaily) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = WeatlyTextSecondary
                    )
                }

                AnimatedVisibility(visible = showExtendedDaily) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        forecast.daily.forEachIndexed { idx, day ->
                            DailyRow(day = day, tempUnit = tempUnit)
                            if (idx < forecast.daily.lastIndex) {
                                HorizontalDivider(color = WeatlyHairline.copy(alpha = 0.6f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Atmospheric Snapshot
                AtmosphericDetailsBlock(forecast = forecast, windUnit = windUnit)
            }

            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}

@Composable
private fun MetricColumn(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = WeatlyTextPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp
            ),
            color = WeatlyTextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = WeatlyTextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    trailing: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = WeatlyTextPrimary
        )
        if (!trailing.isNullOrBlank()) {
            Text(
                text = "Wind $trailing",
                style = MaterialTheme.typography.labelSmall,
                color = WeatlyTextSecondary
            )
        }
    }
}

@Composable
private fun HourlyPill(
    hour: HourlyForecastItem,
    tempUnit: TemperatureUnit
) {
    Column(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .background(WeatlySurface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = hour.hourLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (hour.hourLabel == "NOW") WeatlyTextPrimary else WeatlyTextSecondary
        )
        WeatherHeroIllustration(
            visualKind = WeatherMappers.weatherVisualKind(hour.weatherCode),
            strokeColor = WeatlyTextSecondary,
            modifier = Modifier.size(28.dp, 22.dp)
        )
        Text(
            text = WeatherMappers.formatTempValue(hour.temperatureC, tempUnit),
            style = MaterialTheme.typography.labelLarge,
            color = WeatlyTextPrimary
        )
        Text(
            text = "${hour.precipitationProbability}%",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = WeatlyTextTertiary
        )
    }
}

@Composable
private fun DailyRow(
    day: DailyForecastItem,
    tempUnit: TemperatureUnit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = day.dayLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = WeatlyTextPrimary,
            modifier = Modifier.width(64.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeatherHeroIllustration(
                visualKind = WeatherMappers.weatherVisualKind(day.weatherCode),
                strokeColor = WeatlyTextSecondary,
                modifier = Modifier.size(26.dp, 20.dp)
            )
            if (day.precipitationProbabilityMax >= 20) {
                Text(
                    text = "${day.precipitationProbabilityMax}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = WeatlyTextTertiary
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = WeatherMappers.formatTempValue(day.minTempC, tempUnit),
                style = MaterialTheme.typography.labelLarge,
                color = WeatlyTextSecondary
            )
            Text(
                text = WeatherMappers.formatTempValue(day.maxTempC, tempUnit),
                style = MaterialTheme.typography.labelLarge,
                color = WeatlyTextPrimary
            )
        }
    }
}

@Composable
private fun AtmosphericDetailsBlock(
    forecast: WeatherForecastData,
    windUnit: WindSpeedUnit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(WeatlySurface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DetailKeyValueRow("Wind", WeatherMappers.formatWindSpeed(forecast.windSpeedKmh, windUnit))
        DetailKeyValueRow("Gusts", WeatherMappers.formatWindSpeed(forecast.windGustsKmh, windUnit))
        DetailKeyValueRow("Pressure", "${forecast.pressureHpa.roundToInt()} hPa")
        DetailKeyValueRow(
            "Visibility",
            "${String.format(java.util.Locale.US, "%.1f", forecast.visibilityMeters / 1000.0)} km"
        )
    }
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = WeatlyTextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = WeatlyTextPrimary
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF161616)
@Composable
private fun ForecastScreenPreview() {
    WeatlyTheme {
        ForecastScreen(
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
            windUnit = WindSpeedUnit.KMH,
            isLoading = false,
            onLocationClick = {}
        )
    }
}
