package com.example.ui.imagery

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.repository.WeatherMappers
import com.example.model.RadarLayerMode
import com.example.model.RadarMapsData
import com.example.model.TemperatureUnit
import com.example.model.WeatherForecastData
import com.example.ui.components.LocationHeader
import com.example.ui.radar.OsmDarkRadarMapView
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyHairline
import com.example.ui.theme.WeatlySurface
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTextTertiary
import kotlin.math.roundToInt

@Composable
fun WeatherImageryScreen(
    radarData: RadarMapsData?,
    forecast: WeatherForecastData?,
    cityName: String,
    latitude: Double,
    longitude: Double,
    isGpsLocation: Boolean,
    tempUnit: TemperatureUnit,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestSatFrame = radarData?.satelliteFrames?.lastOrNull()
    val host = radarData?.host ?: "https://tilecache.rainviewer.com"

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
                subtitle = "Satellite & Atmospheric Curves",
                isGpsLocation = isGpsLocation,
                onLocationClick = onLocationClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Satellite Infrared Map Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(WeatlySurface)
            ) {
                OsmDarkRadarMapView(
                    latitude = latitude,
                    longitude = longitude,
                    radarHost = host,
                    activeFrame = latestSatFrame,
                    layerMode = RadarLayerMode.CLOUDS,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(WeatlyBackground.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    val timeLabel = latestSatFrame?.let {
                        WeatherMappers.formatEpochTimeShort(it.timestampEpochSec, forecast?.timezone ?: "UTC")
                    } ?: "Latest"
                    Text(
                        text = "Infrared Cloud Deck • $timeLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = WeatlyTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 24h Temperature Curve
            if (forecast != null && forecast.hourly.isNotEmpty()) {
                val hours = forecast.hourly.take(18)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(WeatlySurface)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "24h Temperature Trend",
                            style = MaterialTheme.typography.titleMedium,
                            color = WeatlyTextPrimary
                        )
                        val minT = hours.minOf { it.temperatureC }
                        val maxT = hours.maxOf { it.temperatureC }
                        Text(
                            text = "${WeatherMappers.formatTempValue(minT, tempUnit)} / ${WeatherMappers.formatTempValue(maxT, tempUnit)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WeatlyTextSecondary
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                    ) {
                        val minVal = hours.minOf { it.temperatureC }
                        val maxVal = hours.maxOf { it.temperatureC }
                        val span = (maxVal - minVal).coerceAtLeast(1.0)
                        val stepX = size.width / (hours.size - 1).coerceAtLeast(1)

                        val path = Path()
                        hours.forEachIndexed { idx, item ->
                            val x = idx * stepX
                            val norm = ((item.temperatureC - minVal) / span).toFloat()
                            val y = size.height - (norm * (size.height - 20f)) - 10f
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            color = WeatlyTextPrimary,
                            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                        )
                        hours.forEachIndexed { idx, item ->
                            if (idx % 4 == 0 || idx == hours.lastIndex) {
                                val x = idx * stepX
                                val norm = ((item.temperatureC - minVal) / span).toFloat()
                                val y = size.height - (norm * (size.height - 20f)) - 10f
                                drawCircle(WeatlyTextPrimary, radius = 5f, center = Offset(x, y))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = hours.first().hourLabel, style = MaterialTheme.typography.labelSmall, color = WeatlyTextTertiary)
                        Text(text = hours[hours.size / 2].hourLabel, style = MaterialTheme.typography.labelSmall, color = WeatlyTextTertiary)
                        Text(text = hours.last().hourLabel, style = MaterialTheme.typography.labelSmall, color = WeatlyTextTertiary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cloud Cover & Daylight Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(WeatlySurface)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sky & Solar Profile",
                        style = MaterialTheme.typography.titleMedium,
                        color = WeatlyTextPrimary
                    )
                    HorizontalDivider(color = WeatlyHairline)
                    ImageryStatRow("Cloud Cover", "${forecast.cloudCoverPercent}%")
                    ImageryStatRow("UV Radiation Index", "${forecast.uvIndex.roundToInt()}")
                    ImageryStatRow(
                        "Sunrise",
                        forecast.daily.firstOrNull()?.sunriseIso?.substringAfter("T") ?: "—"
                    )
                    ImageryStatRow(
                        "Sunset",
                        forecast.daily.firstOrNull()?.sunsetIso?.substringAfter("T") ?: "—"
                    )
                }
            }

            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
private fun ImageryStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = WeatlyTextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = WeatlyTextPrimary)
    }
}
