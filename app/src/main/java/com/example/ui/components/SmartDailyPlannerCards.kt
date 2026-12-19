package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CityWeatherSnapshot
import com.example.data.model.CulturalRegion
import com.example.data.model.DailyWeatherForecast
import com.example.data.model.POPULAR_INDIAN_WEATHER_CITIES
import com.example.data.model.SmartDailyOutfitRecommendation
import com.example.data.model.WeatherCondition
import com.example.ui.UiState
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import java.text.SimpleDateFormat
import java.util.Locale

fun weatherConditionIcon(condition: WeatherCondition): ImageVector = when (condition) {
    WeatherCondition.CLEAR -> Icons.Outlined.WbSunny
    WeatherCondition.PARTLY_CLOUDY -> Icons.Outlined.WbCloudy
    WeatherCondition.CLOUDY, WeatherCondition.FOG -> Icons.Outlined.Cloud
    WeatherCondition.DRIZZLE -> Icons.Outlined.Grain
    WeatherCondition.RAIN, WeatherCondition.HEAVY_RAIN -> Icons.Outlined.WaterDrop
    WeatherCondition.THUNDERSTORM -> Icons.Outlined.Thunderstorm
    WeatherCondition.SNOW -> Icons.Outlined.AcUnit
    WeatherCondition.UNKNOWN -> Icons.Outlined.WbCloudy
}

@Composable
fun CalendarWeatherForecastBanner(
    activeCity: String,
    weatherState: UiState<CityWeatherSnapshot>,
    selectedDateKey: String,
    todayDateKey: String,
    onSelectDate: (String) -> Unit,
    onSelectCity: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val activeRegion = remember(activeCity) { CulturalRegion.fromCity(activeCity) }
    var showCustomCityDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .padding(14.dp)
            .testTag("planner_weather_banner"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.smart_planner_eyebrow),
                    style = EditorialEyebrowStyle,
                    color = tokens.cobaltAccent
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = tokens.cobaltAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = (weatherState as? UiState.Success)?.data?.resolvedLabel ?: activeCity,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    val snapshot = (weatherState as? UiState.Success)?.data
                    if (snapshot != null) {
                        EditorialTagPill(
                            text = if (snapshot.isCachedFallback) {
                                stringResource(R.string.smart_planner_cached_badge)
                            } else {
                                stringResource(R.string.smart_planner_live_badge)
                            },
                            containerColor = if (snapshot.isCachedFallback) {
                                tokens.zariGoldContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (snapshot.isCachedFallback) {
                                tokens.onZariGoldContainer
                            } else {
                                tokens.cobaltAccent
                            }
                        )
                    }
                }
                if (activeRegion != CulturalRegion.PAN_INDIA) {
                    Text(
                        text = "${activeRegion.label} cultural calendar active",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("planner_weather_refresh_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.smart_planner_refresh_cd),
                    tint = tokens.cobaltAccent
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("planner_weather_city_row")
        ) {
            items(POPULAR_INDIAN_WEATHER_CITIES, key = { it }) { city ->
                EditorialSelectableChip(
                    label = city,
                    selected = activeCity.equals(city, ignoreCase = true),
                    onClick = { onSelectCity(city) },
                    modifier = Modifier.testTag("planner_city_chip_${city.lowercase()}")
                )
            }
            item(key = "custom_city_chip") {
                EditorialSelectableChip(
                    label = stringResource(R.string.smart_planner_custom_city),
                    selected = POPULAR_INDIAN_WEATHER_CITIES.none { it.equals(activeCity, ignoreCase = true) },
                    onClick = { showCustomCityDialog = true },
                    modifier = Modifier.testTag("planner_city_custom_btn")
                )
            }
        }

        when (weatherState) {
            is UiState.Loading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("planner_weather_loading"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = tokens.cobaltAccent
                    )
                    Text(
                        text = stringResource(R.string.smart_planner_loading),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            is UiState.Error -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.vermilionContainer, MaterialTheme.shapes.small)
                        .border(0.5.dp, tokens.vermilionCampaign.copy(alpha = 0.4f), MaterialTheme.shapes.small)
                        .padding(10.dp)
                        .testTag("planner_weather_error"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = "Weather unavailable",
                            tint = tokens.onVermilionContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = weatherState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.onVermilionContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("planner_weather_retry_btn"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(stringResource(R.string.smart_planner_retry))
                    }
                }
            }

            is UiState.Success -> {
                val forecasts = weatherState.data.dailyForecasts
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("planner_weather_strip")
                ) {
                    items(forecasts, key = { it.dateKey }) { day ->
                        ForecastDayChip(
                            forecast = day,
                            isSelected = day.dateKey == selectedDateKey,
                            isToday = day.dateKey == todayDateKey,
                            onClick = { onSelectDate(day.dateKey) }
                        )
                    }
                }
            }
        }
    }

    if (showCustomCityDialog) {
        var inputCity by remember(activeCity) { mutableStateOf(activeCity) }
        EditorialDialog(
            onDismissRequest = { showCustomCityDialog = false },
            eyebrow = "FORECAST LOCATION",
            title = "Choose Your City",
            confirmAction = {
                Button(
                    onClick = {
                        val cleaned = inputCity.trim()
                        if (cleaned.isNotBlank()) {
                            onSelectCity(cleaned)
                        }
                        showCustomCityDialog = false
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("planner_custom_city_apply_btn")
                ) {
                    Text(stringResource(R.string.smart_planner_apply))
                }
            },
            dismissAction = {
                OutlinedButton(
                    onClick = { showCustomCityDialog = false },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(stringResource(R.string.smart_planner_cancel))
                }
            }
        ) {
            OutlinedTextField(
                value = inputCity,
                onValueChange = { inputCity = it.take(60) },
                label = { Text(stringResource(R.string.smart_planner_city_hint)) },
                leadingIcon = { Icon(Icons.Outlined.EditLocationAlt, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("planner_custom_city_input")
            )
        }
    }
}

@Composable
private fun ForecastDayChip(
    forecast: DailyWeatherForecast,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val dayShort = remember(forecast.dateKey, isToday) {
        if (isToday) {
            "Today"
        } else {
            val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(forecast.dateKey) }.getOrNull()
            if (parsed != null) SimpleDateFormat("EEE", Locale.US).format(parsed) else forecast.dateKey.takeLast(2)
        }
    }
    val dateNum = remember(forecast.dateKey) {
        val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(forecast.dateKey) }.getOrNull()
        if (parsed != null) SimpleDateFormat("dd", Locale.US).format(parsed) else ""
    }
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        forecast.needsRainGear -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val fgColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val subColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        forecast.needsRainGear -> tokens.cobaltAccent.copy(alpha = 0.45f)
        else -> tokens.hairlineBorder
    }

    Column(
        modifier = Modifier
            .width(68.dp)
            .defaultMinSize(minHeight = 84.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(0.75.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag("planner_forecast_day_${forecast.dateKey}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = dayShort.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = subColor,
            maxLines = 1
        )
        Text(
            text = dateNum,
            style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle).copy(fontWeight = FontWeight.SemiBold),
            color = fgColor
        )
        Icon(
            imageVector = weatherConditionIcon(forecast.condition),
            contentDescription = forecast.condition.label,
            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else if (forecast.needsRainGear) tokens.cobaltAccent else tokens.zariGold,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "${forecast.roundedMaxC}°/${forecast.roundedMinC}°",
            style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
            color = fgColor,
            maxLines = 1
        )
        if (forecast.precipitationProbPct >= 25) {
            Text(
                text = "${forecast.precipitationProbPct}%",
                style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else tokens.cobaltAccent,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SmartDailyOutfitRecommendationCard(
    recommendation: SmartDailyOutfitRecommendation,
    isScheduled: Boolean,
    onSchedule: (SmartDailyOutfitRecommendation) -> Unit,
    onPreview: (SmartDailyOutfitRecommendation) -> Unit,
    onRemixInStudio: (SmartDailyOutfitRecommendation) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val event = recommendation.culturalEvent
    val weather = recommendation.weather

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(
                width = if (event != null) 1.25.dp else 0.75.dp,
                color = if (event != null) tokens.goldHairlineBorder else tokens.hairlineBorder,
                shape = MaterialTheme.shapes.large
            )
            .padding(16.dp)
            .testTag("smart_daily_recommendation_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = if (event != null) tokens.zariGold else tokens.cobaltAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (event != null) {
                            if (recommendation.isRegionalEventMatch) "REGIONAL EVENT + WEATHER PICK" else "CULTURAL EVENT + WEATHER PICK"
                        } else {
                            "SMART DAILY WEAR PICK"
                        },
                        style = EditorialEyebrowStyle,
                        color = if (event != null) tokens.zariGold else tokens.cobaltAccent
                    )
                }
                Text(
                    text = recommendation.outfit.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            EditorialTagPill(
                text = "${recommendation.readinessScore}% fit",
                containerColor = if (event != null) tokens.zariGoldContainer else MaterialTheme.colorScheme.primaryContainer,
                contentColor = if (event != null) tokens.onZariGoldContainer else tokens.cobaltAccent
            )
        }

        // Weather & Cultural event context badges
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (weather != null) {
                item(key = "weather_pill") {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (weather.needsRainGear) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(0.5.dp, tokens.hairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = weatherConditionIcon(weather.condition),
                                contentDescription = null,
                                tint = tokens.cobaltAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = recommendation.weatherBadgeLabel,
                                style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                item(key = "humidity_pill") {
                    EditorialTagPill(
                        text = "Humidity ${weather.humidityPct}%",
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (event != null) {
                item(key = "event_pill") {
                    EditorialTagPill(
                        text = "${event.title} · ${event.culturalRegion.label}",
                        containerColor = tokens.zariGoldContainer,
                        contentColor = tokens.onZariGoldContainer
                    )
                }
            }
        }

        if (recommendation.weatherAlertText != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (weather?.needsRainGear == true) MaterialTheme.colorScheme.primaryContainer else tokens.vermilionContainer,
                        MaterialTheme.shapes.small
                    )
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (weather?.needsRainGear == true) Icons.Outlined.WaterDrop else Icons.Outlined.WarningAmber,
                    contentDescription = "Weather advisory",
                    tint = if (weather?.needsRainGear == true) tokens.cobaltAccent else tokens.onVermilionContainer,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = recommendation.weatherAlertText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (weather?.needsRainGear == true) MaterialTheme.colorScheme.onPrimaryContainer else tokens.onVermilionContainer
                )
            }
        }

        // Garment strip
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(recommendation.garments, key = { it.id }) { garment ->
                Column(
                    modifier = Modifier.width(74.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GarmentVisualThumbnail(
                        garment = garment,
                        modifier = Modifier.size(66.dp),
                        cornerRadius = 10.dp
                    )
                    Text(
                        text = garment.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = garment.fabric.ifBlank { garment.category },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Text(
            text = recommendation.rationale,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Fabric: ${recommendation.fabricAdvisory}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Styling: ${recommendation.layeringTip}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (recommendation.laundryWarnings.isNotEmpty()) {
            Text(
                text = "Laundry note: ${recommendation.laundryWarnings.joinToString(" · ")}. Alternatives picked.",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.vermilionCampaign
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onSchedule(recommendation) },
                shape = MaterialTheme.shapes.medium,
                colors = if (isScheduled) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = tokens.cobaltAccent
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("smart_daily_schedule_btn")
            ) {
                Icon(
                    imageVector = if (isScheduled) Icons.Outlined.CheckCircle else Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isScheduled) {
                        stringResource(R.string.smart_planner_scheduled)
                    } else {
                        stringResource(R.string.smart_planner_schedule_look)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = { onPreview(recommendation) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("smart_daily_preview_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = stringResource(R.string.smart_planner_preview),
                    modifier = Modifier.size(16.dp)
                )
            }
            OutlinedButton(
                onClick = { onRemixInStudio(recommendation) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("smart_daily_remix_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = stringResource(R.string.smart_planner_remix),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
