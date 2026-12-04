package com.example.ui.menu

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.WeatlyBackground
import com.example.ui.theme.WeatlyTextPrimary
import com.example.ui.theme.WeatlyTextSecondary
import com.example.ui.theme.WeatlyTheme

enum class WeatlyDestination(val route: String) {
    SETTINGS("settings"),
    FORECAST("forecast"),
    AIR_QUALITY("air_quality"),
    POLLEN_INDEX("pollen_index"),
    OUTFIT_SUGGESTIONS("outfit_suggestions"),
    WEATHER_ALERTS("weather_alerts"),
    WEATHER_IMAGERY("weather_imagery"),
    RADAR_MAPS("radar_maps")
}

@Composable
fun MenuScreen(
    currentDestination: WeatlyDestination,
    onSelectDestination: (WeatlyDestination) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    val items = listOf(
        WeatlyDestination.SETTINGS to stringResource(R.string.menu_settings),
        WeatlyDestination.FORECAST to stringResource(R.string.menu_forecast),
        WeatlyDestination.AIR_QUALITY to stringResource(R.string.menu_air_quality),
        WeatlyDestination.POLLEN_INDEX to stringResource(R.string.menu_pollen_index),
        WeatlyDestination.OUTFIT_SUGGESTIONS to stringResource(R.string.menu_outfit_suggestions),
        WeatlyDestination.WEATHER_ALERTS to stringResource(R.string.menu_weather_alerts),
        WeatlyDestination.WEATHER_IMAGERY to stringResource(R.string.menu_weather_imagery),
        WeatlyDestination.RADAR_MAPS to stringResource(R.string.menu_radar_maps)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WeatlyBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .padding(horizontal = 48.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(36.dp))
            items.forEach { (destination, label) ->
                val isSelected = destination == currentDestination
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectDestination(destination) }
                        .padding(vertical = 12.dp)
                        .testTag("menu_item_${destination.route}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 23.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                        ),
                        color = if (isSelected) WeatlyTextPrimary else WeatlyTextSecondary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF161616)
@Composable
private fun MenuScreenPreview() {
    WeatlyTheme {
        MenuScreen(
            currentDestination = WeatlyDestination.FORECAST,
            onSelectDestination = {},
            onDismiss = {}
        )
    }
}
