package com.example.ui.airquality

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AirQualityData
import com.example.model.AqiSeverity
import com.example.model.PollutantReading
import com.example.ui.components.LocationHeader
import com.example.ui.theme.AqiCoral
import com.example.ui.theme.AqiGreen
import com.example.ui.theme.AqiOrange
import com.example.ui.theme.AqiPurple
import com.example.ui.theme.AqiRed
import com.example.ui.theme.AqiYellow
import com.example.ui.theme.SpectrumColors
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyHairline
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTextTertiary
import com.example.ui.theme.WeatlyTheme
import com.example.ui.theme.WeatlyTrackMuted

@Composable
fun AirQualityScreen(
    airQuality: AirQualityData?,
    cityName: String,
    isGpsLocation: Boolean,
    isLoading: Boolean,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAllPollutants by rememberSaveable { mutableStateOf(false) }

    val severityColor = when (airQuality?.severity) {
        AqiSeverity.GOOD -> AqiGreen
        AqiSeverity.FAIR -> AqiYellow
        AqiSeverity.MODERATE -> AqiOrange
        AqiSeverity.POOR -> AqiCoral
        AqiSeverity.VERY_POOR -> AqiRed
        AqiSeverity.HAZARDOUS -> AqiPurple
        null -> WeatlyTextSecondary
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WeatlyBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        // Subtle ambient radial glow behind AQI score matching the reference screenshot
        if (airQuality != null) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            severityColor.copy(alpha = 0.16f),
                            severityColor.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.56f),
                        radius = size.width * 0.72f
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LocationHeader(
                cityName = airQuality?.cityName ?: cityName,
                subtitle = null,
                isGpsLocation = isGpsLocation,
                onLocationClick = onLocationClick
            )

            Spacer(modifier = Modifier.height(52.dp))

            Text(
                text = airQuality?.aqiScore?.toString() ?: "--",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 52.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = WeatlyTextPrimary,
                modifier = Modifier.testTag("aqi_score_text")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = airQuality?.severity?.label
                    ?: if (isLoading) "Loading air quality..." else "Air quality unavailable",
                style = MaterialTheme.typography.bodyLarge,
                color = severityColor
            )

            Spacer(modifier = Modifier.height(108.dp))

            if (airQuality != null) {
                val pollutants = listOf(
                    airQuality.coReading,
                    airQuality.no2Reading,
                    airQuality.o3Reading,
                    airQuality.pm10Reading,
                    airQuality.pm25Reading,
                    airQuality.so2Reading
                )

                // Six Vertical Pollutant Bars
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    pollutants.forEach { reading ->
                        PollutantVerticalBar(
                            reading = reading,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Multi-stop horizontal spectrum bar with crisp white tick indicator
                AqiSpectrumBar(
                    fraction = airQuality.spectrumFraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                )

                Spacer(modifier = Modifier.height(34.dp))

                // Breakdown Rows
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PollutantKeyValueRow(
                        label = stringResource(R.string.dominant_pollutant),
                        valueText = airQuality.dominantPollutantName,
                        unitText = ""
                    )
                    PollutantKeyValueRow(
                        label = stringResource(R.string.carbon_monoxide),
                        valueText = airQuality.coReading.formattedValue,
                        unitText = airQuality.coReading.unitLabel
                    )
                    PollutantKeyValueRow(
                        label = stringResource(R.string.nitrogen_dioxide),
                        valueText = airQuality.no2Reading.formattedValue,
                        unitText = airQuality.no2Reading.unitLabel
                    )

                    AnimatedVisibility(visible = showAllPollutants) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            HorizontalDivider(color = WeatlyHairline)
                            PollutantKeyValueRow(
                                label = stringResource(R.string.particulate_pm25),
                                valueText = airQuality.pm25Reading.formattedValue,
                                unitText = airQuality.pm25Reading.unitLabel
                            )
                            PollutantKeyValueRow(
                                label = stringResource(R.string.particulate_pm10),
                                valueText = airQuality.pm10Reading.formattedValue,
                                unitText = airQuality.pm10Reading.unitLabel
                            )
                            PollutantKeyValueRow(
                                label = stringResource(R.string.ozone),
                                valueText = airQuality.o3Reading.formattedValue,
                                unitText = airQuality.o3Reading.unitLabel
                            )
                            PollutantKeyValueRow(
                                label = stringResource(R.string.sulfur_dioxide),
                                valueText = airQuality.so2Reading.formattedValue,
                                unitText = airQuality.so2Reading.unitLabel
                            )
                        }
                    }

                    Text(
                        text = if (showAllPollutants) "Hide extra pollutants" else "Show PM₂.₅, PM₁₀, O₃ & SO₂",
                        style = MaterialTheme.typography.labelLarge,
                        color = WeatlyTextSecondary,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { showAllPollutants = !showAllPollutants }
                            .padding(vertical = 8.dp)
                            .testTag("toggle_all_pollutants")
                    )
                }
            }

            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
private fun PollutantVerticalBar(
    reading: PollutantReading,
    modifier: Modifier = Modifier
) {
    val barColor = when {
        reading.normalizedLevel < 0.12f -> WeatlyTextPrimary
        reading.normalizedLevel < 0.35f -> AqiYellow
        reading.normalizedLevel < 0.65f -> AqiOrange
        else -> AqiRed
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .width(6.dp)
                .height(92.dp)
        ) {
            val radius = CornerRadius(size.width / 2f, size.width / 2f)
            // Background track
            drawRoundRect(
                color = WeatlyTrackMuted,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = radius
            )
            // Filled bottom-up bar
            val fillH = (size.height * reading.normalizedLevel).coerceAtLeast(size.width)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(0f, size.height - fillH),
                size = Size(size.width, fillH),
                cornerRadius = radius
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = formatChemicalSymbol(reading.symbol),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
            color = WeatlyTextSecondary
        )
    }
}

@Composable
private fun AqiSpectrumBar(
    fraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barH = 3.dp.toPx()
        val cy = size.height / 2f
        drawRoundRect(
            brush = Brush.horizontalGradient(colors = SpectrumColors),
            topLeft = Offset(0f, cy - barH / 2f),
            size = Size(size.width, barH),
            cornerRadius = CornerRadius(barH / 2f, barH / 2f)
        )
        val tickX = (size.width * fraction).coerceIn(4f, size.width - 4f)
        drawLine(
            color = WeatlyTextPrimary,
            start = Offset(tickX, 0f),
            end = Offset(tickX, size.height),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PollutantKeyValueRow(
    label: String,
    valueText: String,
    unitText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = WeatlyTextPrimary,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = WeatlyTextPrimary
            )
            if (unitText.isNotBlank()) {
                Text(
                    text = unitText,
                    style = MaterialTheme.typography.labelSmall,
                    color = WeatlyTextTertiary
                )
            }
        }
    }
}

private fun formatChemicalSymbol(symbol: String) = buildAnnotatedString {
    when (symbol) {
        "NO₂" -> {
            append("NO")
            withStyle(SpanStyle(fontSize = 9.sp, baselineShift = BaselineShift.Subscript)) { append("2") }
        }
        "O₃" -> {
            append("O")
            withStyle(SpanStyle(fontSize = 9.sp, baselineShift = BaselineShift.Subscript)) { append("3") }
        }
        "PM₁₀" -> {
            append("PM")
            withStyle(SpanStyle(fontSize = 9.sp, baselineShift = BaselineShift.Subscript)) { append("10") }
        }
        "PM₂.₅" -> {
            append("PM")
            withStyle(SpanStyle(fontSize = 9.sp, baselineShift = BaselineShift.Subscript)) { append("2.5") }
        }
        "SO₂" -> {
            append("SO")
            withStyle(SpanStyle(fontSize = 9.sp, baselineShift = BaselineShift.Subscript)) { append("2") }
        }
        else -> append(symbol)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF161616)
@Composable
private fun AirQualityScreenPreview() {
    WeatlyTheme {
        AirQualityScreen(
            airQuality = AirQualityData(
                cityName = "Sibiu",
                aqiScore = 33,
                usAqi = 75,
                severity = AqiSeverity.POOR,
                spectrumFraction = 0.67f,
                dominantPollutantName = "Fine Particulate Matter",
                coReading = PollutantReading("CO", "Carbon Monoxide", 400.0, "0.35", "ppm", 0.08f),
                no2Reading = PollutantReading("NO₂", "Nitrogen Dioxide", 52.6, "28", "ppb", 0.25f),
                o3Reading = PollutantReading("O₃", "Ozone", 20.0, "10", "ppb", 0.11f),
                pm10Reading = PollutantReading("PM₁₀", "Coarse Particulate Matter", 62.0, "62.0", "μg/m³", 0.86f),
                pm25Reading = PollutantReading("PM₂.₅", "Fine Particulate Matter", 44.0, "44.0", "μg/m³", 0.88f),
                so2Reading = PollutantReading("SO₂", "Sulfur Dioxide", 5.0, "2", "ppb", 0.05f),
                fetchedAtMillis = 0L
            ),
            cityName = "Sibiu",
            isGpsLocation = false,
            isLoading = false,
            onLocationClick = {}
        )
    }
}
