package com.example.ui.pollen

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PollenCategoryDetail
import com.example.model.PollenData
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
import com.example.ui.theme.WeatlyTheme
import java.util.Locale

@Composable
fun PollenScreen(
    pollen: PollenData?,
    cityName: String,
    isGpsLocation: Boolean,
    isLoading: Boolean,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                cityName = pollen?.cityName ?: cityName,
                subtitle = null,
                isGpsLocation = isGpsLocation,
                onLocationClick = onLocationClick
            )

            Spacer(modifier = Modifier.height(56.dp))

            if (pollen != null) {
                if (pollen.isAvailable) {
                    val accent = severityColor(pollen.overallIndexOutOf5)

                    Text(
                        text = buildAnnotatedString {
                            append("${pollen.overallIndexOutOf5}")
                            withStyle(SpanStyle(color = WeatlyTextTertiary, fontSize = 30.sp)) {
                                append("/5")
                            }
                        },
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 54.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = WeatlyTextPrimary,
                        modifier = Modifier.testTag("pollen_index_score")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pollen.dominantCategoryLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = WeatlyTextPrimary
                        )
                        Text(
                            text = pollen.overallSeverityLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = accent
                        )
                    }

                    Spacer(modifier = Modifier.height(48.dp))

                    // Trio summary (Grass / Tree / Weed) inspired by IMG_4402
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PollenCategoryPill(
                            icon = Icons.Outlined.Grass,
                            detail = pollen.grassSummary,
                            isDominant = pollen.dominantCategoryLabel == pollen.grassSummary.name
                        )
                        PollenCategoryPill(
                            icon = Icons.Outlined.Park,
                            detail = pollen.treeSummary,
                            isDominant = pollen.dominantCategoryLabel == pollen.treeSummary.name
                        )
                        PollenCategoryPill(
                            icon = Icons.Outlined.Eco,
                            detail = pollen.weedSummary,
                            isDominant = pollen.dominantCategoryLabel == pollen.weedSummary.name
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    HorizontalDivider(color = WeatlyHairline)
                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pollen.speciesDetails.forEach { item ->
                            PollenSpeciesRow(item)
                        }
                    }
                } else {
                    // Graceful fallback when regional CAMS pollen data is null/unavailable
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = null,
                        tint = WeatlyTextSecondary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Pollen Unavailable",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WeatlyTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = pollen.unavailableReason
                            ?: "Pollen observations are seasonal or limited to European CAMS coverage.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WeatlyTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(WeatlySurface)
                            .padding(18.dp)
                    )
                }
            } else {
                Text(
                    text = if (isLoading) "Loading pollen telemetry..." else "No pollen data cached yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WeatlyTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
private fun PollenCategoryPill(
    icon: ImageVector,
    detail: PollenCategoryDetail,
    isDominant: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = detail.name,
            tint = if (isDominant) WeatlyTextPrimary else WeatlyTextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = detail.group,
            style = MaterialTheme.typography.labelSmall,
            color = if (isDominant) WeatlyTextPrimary else WeatlyTextSecondary
        )
        Text(
            text = "${detail.levelOutOf5}/5",
            style = MaterialTheme.typography.labelLarge,
            color = severityColor(detail.levelOutOf5)
        )
        if (isDominant) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(WeatlyTextPrimary)
            )
        } else {
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun PollenSpeciesRow(item: PollenCategoryDetail) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                color = WeatlyTextPrimary
            )
            Text(
                text = item.group,
                style = MaterialTheme.typography.labelSmall,
                color = WeatlyTextTertiary
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.grainsPerCubicMeter?.let {
                    "${String.format(Locale.US, "%.1f", it)} gr/m³"
                } ?: "—",
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = WeatlyTextSecondary
            )
            Text(
                text = item.severityLabel,
                style = MaterialTheme.typography.labelLarge,
                color = severityColor(item.levelOutOf5)
            )
        }
    }
}

private fun severityColor(level: Int): Color = when (level) {
    0, 1 -> AqiGreen
    2 -> AqiYellow
    3 -> AqiOrange
    else -> AqiRed
}

@Preview(showBackground = true, backgroundColor = 0xFF161616)
@Composable
private fun PollenScreenPreview() {
    WeatlyTheme {
        PollenScreen(
            pollen = PollenData(
                cityName = "Paris",
                isAvailable = true,
                overallIndexOutOf5 = 2,
                dominantCategoryLabel = "Weed Pollen",
                overallSeverityLabel = "Low",
                grassSummary = PollenCategoryDetail("Grass Pollen", "Grass", 4.0, 1, "Low"),
                treeSummary = PollenCategoryDetail("Tree Pollen", "Tree", 2.0, 1, "Low"),
                weedSummary = PollenCategoryDetail("Weed Pollen", "Weed", 12.0, 2, "Low"),
                speciesDetails = listOf(
                    PollenCategoryDetail("Grass", "Grass", 4.0, 1, "Low"),
                    PollenCategoryDetail("Birch", "Tree", 2.0, 1, "Low"),
                    PollenCategoryDetail("Ragweed", "Weed", 12.0, 2, "Low")
                ),
                fetchedAtMillis = 0L
            ),
            cityName = "Paris",
            isGpsLocation = false,
            isLoading = false,
            onLocationClick = {}
        )
    }
}
