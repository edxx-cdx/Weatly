package com.example.ui.alerts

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.repository.WeatherMappers
import com.example.model.AirQualityData
import com.example.model.AlertSeverityLevel
import com.example.model.WeatherAlertItem
import com.example.model.WeatherForecastData
import com.example.ui.components.LocationHeader
import com.example.ui.theme.AqiGreen
import com.example.ui.theme.AqiOrange
import com.example.ui.theme.AqiRed
import com.example.ui.theme.AqiYellow
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyHairline
import com.example.ui.theme.WeatlySurface
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTextTertiary

@Composable
fun WeatherAlertsScreen(
    forecast: WeatherForecastData?,
    airQuality: AirQualityData?,
    cityName: String,
    isGpsLocation: Boolean,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alerts: List<WeatherAlertItem> = remember(forecast, airQuality) {
        if (forecast == null) emptyList()
        else WeatherMappers.buildWeatherAlerts(forecast, airQuality)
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LocationHeader(
                cityName = forecast?.cityName ?: cityName,
                subtitle = "Active Advisories",
                isGpsLocation = isGpsLocation,
                onLocationClick = onLocationClick
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (forecast == null) {
                Text(
                    text = "Load weather telemetry to inspect local advisories.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WeatlyTextSecondary,
                    textAlign = TextAlign.Center
                )
            } else if (alerts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(WeatlySurface)
                        .padding(28.dp)
                        .testTag("alerts_all_clear"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = AqiGreen,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "No Active Advisories",
                        style = MaterialTheme.typography.titleLarge,
                        color = WeatlyTextPrimary
                    )
                    Text(
                        text = "Current temperature, wind, visibility, precipitation, and air quality thresholds are within normal bounds.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WeatlyTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    alerts.forEach { alert ->
                        AlertCard(alert)
                    }
                }
            }

            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
private fun AlertCard(alert: WeatherAlertItem) {
    val accent = when (alert.severity) {
        AlertSeverityLevel.ADVISORY -> AqiYellow
        AlertSeverityLevel.WATCH -> AqiOrange
        AlertSeverityLevel.WARNING -> AqiRed
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(WeatlySurface)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = alert.severity.label,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = alert.severity.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(WeatlyBackground)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = alert.metricBadge,
                    style = MaterialTheme.typography.labelLarge,
                    color = WeatlyTextPrimary
                )
            }
        }

        Text(
            text = alert.title,
            style = MaterialTheme.typography.titleMedium,
            color = WeatlyTextPrimary
        )

        Text(
            text = alert.description,
            style = MaterialTheme.typography.bodyMedium,
            color = WeatlyTextSecondary
        )

        HorizontalDivider(color = WeatlyHairline)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = alert.guidance,
                style = MaterialTheme.typography.labelSmall,
                color = WeatlyTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = alert.timeWindow,
                style = MaterialTheme.typography.labelSmall,
                color = WeatlyTextTertiary,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}
