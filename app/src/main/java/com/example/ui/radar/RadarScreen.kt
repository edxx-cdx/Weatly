package com.example.ui.radar

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.R
import com.example.data.repository.WeatherMappers
import com.example.model.RadarFrame
import com.example.model.RadarLayerMode
import com.example.model.RadarMapsData
import com.example.model.TemperatureUnit
import com.example.model.WeatherForecastData
import com.example.model.WindSpeedUnit
import com.example.ui.components.LocationHeader
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyHairline
import com.example.ui.theme.WeatlySurface
import com.example.ui.theme.WeatlySurfaceElevated
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTrackMuted
import kotlinx.coroutines.delay
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.MapTileProviderBasic
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.TilesOverlay
import java.io.File

@Composable
fun RadarScreen(
    radarData: RadarMapsData?,
    forecast: WeatherForecastData?,
    cityName: String,
    latitude: Double,
    longitude: Double,
    isGpsLocation: Boolean,
    tempUnit: TemperatureUnit,
    windUnit: WindSpeedUnit,
    onRefreshRadar: () -> Unit,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLayer by rememberSaveable { mutableStateOf(RadarLayerMode.RADAR) }
    var isPlaying by rememberSaveable { mutableStateOf(false) }

    val activeFrames: List<RadarFrame> = remember(radarData, selectedLayer) {
        when (selectedLayer) {
            RadarLayerMode.CLOUDS -> radarData?.satelliteFrames?.takeLast(12).orEmpty()
            else -> radarData?.radarFrames.orEmpty()
        }
    }

    var frameIndex by rememberSaveable(selectedLayer) {
        mutableIntStateOf((activeFrames.size - 1).coerceAtLeast(0))
    }

    LaunchedEffect(activeFrames.size) {
        if (activeFrames.isNotEmpty() && frameIndex >= activeFrames.size) {
            frameIndex = activeFrames.lastIndex
        }
    }

    LaunchedEffect(isPlaying, activeFrames) {
        while (isPlaying && activeFrames.isNotEmpty()) {
            delay(700L)
            frameIndex = (frameIndex + 1) % activeFrames.size
        }
    }

    val currentFrame = activeFrames.getOrNull(frameIndex)
    val host = radarData?.host ?: "https://tilecache.rainviewer.com"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WeatlyBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.widthIn(max = 600.dp)) {
            LocationHeader(
                cityName = forecast?.cityName ?: cityName,
                subtitle = null,
                isGpsLocation = isGpsLocation,
                onLocationClick = onLocationClick
            )
        }

        // Layer Filter Chips
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Layers,
                contentDescription = null,
                tint = WeatlyTextSecondary,
                modifier = Modifier.size(16.dp)
            )
            RadarLayerMode.entries.forEach { mode ->
                val selected = mode == selectedLayer
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) WeatlyTextPrimary else WeatlySurface)
                        .clickable {
                            selectedLayer = mode
                            isPlaying = false
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("radar_layer_${mode.name.lowercase()}")
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) WeatlyBackground else WeatlyTextSecondary
                    )
                }
            }
        }

        // Map Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(MaterialTheme.shapes.large)
                .background(WeatlySurface)
        ) {
            OsmDarkRadarMapView(
                latitude = latitude,
                longitude = longitude,
                radarHost = host,
                activeFrame = currentFrame,
                layerMode = selectedLayer,
                modifier = Modifier.fillMaxSize()
            )

            // Telemetry HUD Overlay for active layer
            if (forecast != null) {
                val hudText = when (selectedLayer) {
                    RadarLayerMode.RADAR -> "Precipitation Radar • RainViewer"
                    RadarLayerMode.PRECIPITATION -> "Precip ${forecast.precipitationProbabilityPercent}% • ${forecast.precipitationMm} mm"
                    RadarLayerMode.WIND -> "Wind ${WeatherMappers.formatWindSpeed(forecast.windSpeedKmh, windUnit)} • Gusts ${WeatherMappers.formatWindSpeed(forecast.windGustsKmh, windUnit)}"
                    RadarLayerMode.TEMPERATURE -> "Air ${WeatherMappers.formatTempValue(forecast.temperatureC, tempUnit)} • Feels ${WeatherMappers.formatTempValue(forecast.apparentTemperatureC, tempUnit)}"
                    RadarLayerMode.CLOUDS -> "Cloud Cover ${forecast.cloudCoverPercent}% • IR Satellite"
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(WeatlyBackground.copy(alpha = 0.85f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = hudText,
                        style = MaterialTheme.typography.labelSmall,
                        color = WeatlyTextPrimary
                    )
                }
            }

            IconButton(
                onClick = onRefreshRadar,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(WeatlyBackground.copy(alpha = 0.82f))
                    .testTag("radar_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh),
                    tint = WeatlyTextPrimary
                )
            }
        }

        // Timeline Scrubber Bar
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 76.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(WeatlySurface)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (activeFrames.isNotEmpty()) {
                            isPlaying = !isPlaying
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("radar_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause_radar),
                        tint = WeatlyTextPrimary
                    )
                }

                if (activeFrames.size > 1) {
                    Slider(
                        value = frameIndex.toFloat(),
                        onValueChange = {
                            isPlaying = false
                            frameIndex = it.toInt().coerceIn(0, activeFrames.lastIndex)
                        },
                        valueRange = 0f..activeFrames.lastIndex.toFloat(),
                        steps = (activeFrames.size - 2).coerceAtLeast(0),
                        colors = SliderDefaults.colors(
                            thumbColor = WeatlyTextPrimary,
                            activeTrackColor = WeatlyTextPrimary,
                            inactiveTrackColor = WeatlyTrackMuted
                        ),
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End) {
                    val tz = forecast?.timezone ?: "UTC"
                    Text(
                        text = currentFrame?.let {
                            WeatherMappers.formatEpochTimeShort(it.timestampEpochSec, tz)
                        } ?: "--:--",
                        style = MaterialTheme.typography.labelLarge,
                        color = WeatlyTextPrimary
                    )
                    Text(
                        text = when {
                            currentFrame == null -> "Offline"
                            currentFrame.isNowcast -> "NOWCAST"
                            selectedLayer == RadarLayerMode.CLOUDS -> "SAT IR"
                            else -> "PAST"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = WeatlyTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun OsmDarkRadarMapView(
    latitude: Double,
    longitude: Double,
    radarHost: String,
    activeFrame: RadarFrame?,
    layerMode: RadarLayerMode,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        val cfg = Configuration.getInstance()
        cfg.userAgentValue = "Weatly-Android/1.0"
        cfg.osmdroidBasePath = File(context.cacheDir, "osmdroid")
        cfg.osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles")

        val darkTileSource = object : OnlineTileSourceBase(
            "CartoDarkMatter",
            0,
            18,
            256,
            ".png",
            arrayOf("https://basemaps.cartocdn.com/dark_all/")
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                val z = MapTileIndex.getZoom(pMapTileIndex)
                val x = MapTileIndex.getX(pMapTileIndex)
                val y = MapTileIndex.getY(pMapTileIndex)
                return "${baseUrl}$z/$x/$y.png"
            }
        }

        MapView(context).apply {
            setTileSource(darkTileSource)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(7.0)
            controller.setCenter(GeoPoint(latitude, longitude))
            setBackgroundColor(AndroidColor.parseColor("#161616"))
        }
    }

    LaunchedEffect(latitude, longitude) {
        mapView.controller.animateTo(GeoPoint(latitude, longitude))
    }

    LaunchedEffect(radarHost, activeFrame, layerMode) {
        mapView.overlays.clear()
        val showRainViewerTiles = activeFrame != null && (
            layerMode == RadarLayerMode.RADAR ||
                layerMode == RadarLayerMode.PRECIPITATION ||
                layerMode == RadarLayerMode.CLOUDS
            )
        if (showRainViewerTiles && activeFrame != null) {
            val isSat = layerMode == RadarLayerMode.CLOUDS
            val colorParam = if (isSat) "0/0_0.png" else "2/1_1.png"
            val overlaySource = object : OnlineTileSourceBase(
                "RV_${activeFrame.timestampEpochSec}_${layerMode.name}",
                0,
                12,
                256,
                ".png",
                arrayOf(radarHost)
            ) {
                override fun getTileURLString(pMapTileIndex: Long): String {
                    val z = MapTileIndex.getZoom(pMapTileIndex)
                    val x = MapTileIndex.getX(pMapTileIndex)
                    val y = MapTileIndex.getY(pMapTileIndex)
                    return "$radarHost${activeFrame.path}/256/$z/$x/$y/$colorParam"
                }
            }
            val provider = MapTileProviderBasic(context, overlaySource)
            val tilesOverlay = TilesOverlay(provider, context).apply {
                loadingBackgroundColor = AndroidColor.TRANSPARENT
                loadingLineColor = AndroidColor.TRANSPARENT
            }
            mapView.overlays.add(tilesOverlay)
        }
        mapView.invalidate()
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}
