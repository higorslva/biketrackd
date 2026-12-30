package com.biketrackd.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biketrackd.app.R
import com.biketrackd.app.data.UnitFormatter
import com.biketrackd.app.ui.LocalFontScale

@Composable
private fun WarningLightsRow(state: DashboardState, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WarningLight(
            color = when {
                state.batteryLevel <= 15 -> com.biketrackd.app.ui.theme.WarningRed
                state.batteryLevel <= 40 -> com.biketrackd.app.ui.theme.WarningAmber
                else -> com.biketrackd.app.ui.theme.SpeedLow
            },
            label = "BAT",
            blinking = state.batteryLevel <= 15,
            isCritical = state.batteryLevel <= 15,
        )
        WarningLight(
            color = if (state.showGearWarning) com.biketrackd.app.ui.theme.WarningAmber
            else com.biketrackd.app.ui.theme.SpeedLow,
            label = "ENG",
        )
        WarningLight(
            color = when {
                !state.location.hasFix -> com.biketrackd.app.ui.theme.GpsNoFix
                state.location.speedKmh < 3f -> com.biketrackd.app.ui.theme.GpsWeak
                else -> com.biketrackd.app.ui.theme.GpsFix
            },
            label = "GPS",
            blinking = !state.location.hasFix,
            isCritical = !state.location.hasFix,
        )
        WarningLight(
            color = when (state.thermalLevel) {
                com.biketrackd.app.location.ThermalLevel.NORMAL,
                com.biketrackd.app.location.ThermalLevel.UNKNOWN -> com.biketrackd.app.ui.theme.SpeedLow
                com.biketrackd.app.location.ThermalLevel.WARM -> com.biketrackd.app.ui.theme.WarningAmber
                com.biketrackd.app.location.ThermalLevel.MODERATE,
                com.biketrackd.app.location.ThermalLevel.HOT,
                com.biketrackd.app.location.ThermalLevel.CRITICAL -> com.biketrackd.app.ui.theme.WarningRed
            },
            label = "TMP",
            blinking = state.thermalLevel in listOf(
                com.biketrackd.app.location.ThermalLevel.MODERATE,
                com.biketrackd.app.location.ThermalLevel.HOT,
                com.biketrackd.app.location.ThermalLevel.CRITICAL,
            ),
            isCritical = state.thermalLevel in listOf(
                com.biketrackd.app.location.ThermalLevel.MODERATE,
                com.biketrackd.app.location.ThermalLevel.HOT,
                com.biketrackd.app.location.ThermalLevel.CRITICAL,
            ),
        )
        if (state.wornCritical > 0) {
            WarningLight(
                color = com.biketrackd.app.ui.theme.WarningRed,
                label = "MR",
                blinking = true,
                isCritical = true,
            )
        }
    }
}

@Composable
private fun WeatherValue(state: DashboardState) {
    val localFontScale = LocalFontScale.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = weatherIconPainter(state.weather?.weatherCode ?: -1),
            contentDescription = stringResource(R.string.desc_weather),
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = state.weather?.let {
                UnitFormatter.formatCelsius(Math.round(it.temperature), state.unitSystem)
            } ?: "--",
            fontSize = (16 * localFontScale).sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun GaugeCaption(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        softWrap = false,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
    )
}

@Composable
fun DashboardStandard(
    state: DashboardState,
    modifier: Modifier = Modifier,
    showMenuChip: Boolean = false,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableWidth = maxWidth
        if (maxHeight > maxWidth) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(top = if (showMenuChip) 56.dp else 12.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                WarningLightsRow(state)

                SpeedGauge(state, minOf(260.dp, availableWidth * 0.72f))

                ClockChip()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DataValue(
                            label = stringResource(R.string.label_altitude),
                            value = if (state.location.hasFix)
                                UnitFormatter.formatAltitude(state.location.altitude.toFloat(), state.unitSystem) else "--",
                            valueSize = 16,
                        )
                        DataValue(
                            label = stringResource(R.string.label_grade),
                            value = if (state.location.hasFix)
                                "${if (state.location.slope > 0f) "+" else ""}${String.format("%.0f", state.location.slope)}%" else "--",
                            valueColor = slopeColor(state.location.slope),
                            valueSize = 16,
                        )
                        DataValue(
                            label = stringResource(R.string.label_max),
                            value = if (state.location.hasFix)
                                UnitFormatter.formatSpeed(state.location.maxSpeedKmh, state.unitSystem) else "--",
                            valueSize = 16,
                        )
                        WeatherValue(state)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DataValue(
                            label = stringResource(R.string.label_time),
                            value = formatElapsed(state.location.elapsedSeconds),
                            valueSize = 16,
                        )
                        DataValue(
                            label = stringResource(R.string.label_distance),
                            value = if (state.location.hasFix)
                                UnitFormatter.formatLongDistance(state.location.totalDistanceMeters, state.unitSystem) else "--",
                            valueSize = 16,
                        )
                        DataValue(
                            label = stringResource(R.string.label_total),
                            value = if (state.location.hasFix)
                                UnitFormatter.formatTotalDistance(state.location.totalOdometerMeters, state.unitSystem) else "--",
                            valueSize = 16,
                        )
                        BatteryGauge(
                            level = state.batteryLevel,
                            isCharging = state.isBatteryCharging,
                            modifier = Modifier.size(90.dp),
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DataValue(
                        label = stringResource(R.string.label_altitude),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatAltitude(state.location.altitude.toFloat(), state.unitSystem) else "--",
                        valueSize = 20,
                    )
                    DataValue(
                        label = stringResource(R.string.label_grade),
                        value = if (state.location.hasFix)
                            "${if (state.location.slope > 0f) "+" else ""}${String.format("%.0f", state.location.slope)}%" else "--",
                        valueColor = slopeColor(state.location.slope),
                        valueSize = 20,
                    )
                    DataValue(
                        label = stringResource(R.string.label_max),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatSpeed(state.location.maxSpeedKmh, state.unitSystem) else "--",
                        valueSize = 20,
                    )
                    WeatherValue(state)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier
                        .weight(3f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    WarningLightsRow(state)

                    SpeedGauge(state, 220.dp)

                    Spacer(modifier = Modifier.height(8.dp))

                    ClockChip()
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DataValue(
                        label = stringResource(R.string.label_time),
                        value = formatElapsed(state.location.elapsedSeconds),
                        valueSize = 20,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DataValue(
                        label = stringResource(R.string.label_distance),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatLongDistance(state.location.totalDistanceMeters, state.unitSystem) else "--",
                        valueSize = 20,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DataValue(
                        label = stringResource(R.string.label_total),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatTotalDistance(state.location.totalOdometerMeters, state.unitSystem) else "--",
                        valueSize = 20,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BatteryGauge(
                        level = state.batteryLevel,
                        isCharging = state.isBatteryCharging,
                        modifier = Modifier.size(90.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardCluster(
    state: DashboardState,
    modifier: Modifier = Modifier,
    showMenuChip: Boolean = false,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableWidth = maxWidth
        if (maxHeight > maxWidth) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatusStrip(state = state, warningsStartPadding = if (showMenuChip) 72.dp else 0.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                val smallGauge = minOf(76.dp, availableWidth * 0.20f)
                val speedGauge = minOf(210.dp, availableWidth * 0.54f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(speedGauge),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BatteryGauge(
                            level = state.batteryLevel,
                            isCharging = state.isBatteryCharging,
                            modifier = Modifier.size(smallGauge),
                            strokeWidth = 5.dp,
                            valueSize = 18,
                        )
                        GaugeCaption(stringResource(R.string.label_battery))
                    }

                    SpeedGauge(state, speedGauge, strokeWidth = 11.dp)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SlopeGauge(
                            slope = state.location.slope,
                            hasFix = state.location.hasFix,
                            modifier = Modifier.size(smallGauge),
                            strokeWidth = 5.dp,
                            valueSize = 18,
                        )
                        GaugeCaption(stringResource(R.string.label_grade))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                val valuesSize = if (availableWidth < 400.dp) 12 else 15
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    DataValue(
                        label = stringResource(R.string.label_altitude),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatAltitude(state.location.altitude.toFloat(), state.unitSystem) else "--",
                        valueSize = valuesSize,
                    )
                    DataValue(
                        label = stringResource(R.string.label_max),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatSpeed(state.location.maxSpeedKmh, state.unitSystem) else "--",
                        valueSize = valuesSize,
                    )
                    DataValue(
                        label = stringResource(R.string.label_distance),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatLongDistance(state.location.totalDistanceMeters, state.unitSystem) else "--",
                        valueSize = valuesSize,
                    )
                    DataValue(
                        label = stringResource(R.string.label_total),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatTotalDistance(state.location.totalOdometerMeters, state.unitSystem) else "--",
                        valueSize = valuesSize,
                    )
                    DataValue(
                        label = stringResource(R.string.label_time),
                        value = formatElapsed(state.location.elapsedSeconds),
                        valueSize = valuesSize,
                    )
                }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 8.dp),
            ) {
                StatusStrip(state = state, warningsStartPadding = if (showMenuChip) 48.dp else 0.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1.2f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        BatteryGauge(
                            level = state.batteryLevel,
                            isCharging = state.isBatteryCharging,
                            modifier = Modifier.size(116.dp),
                            strokeWidth = 7.dp,
                            valueSize = 26,
                        )
                        GaugeCaption(stringResource(R.string.label_battery))
                    }

                    Column(
                        modifier = Modifier.weight(2.6f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        SpeedGauge(state, 250.dp, strokeWidth = 11.dp)
                    }

                    Column(
                        modifier = Modifier.weight(1.2f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        SlopeGauge(
                            slope = state.location.slope,
                            hasFix = state.location.hasFix,
                            modifier = Modifier.size(116.dp),
                            strokeWidth = 7.dp,
                            valueSize = 26,
                        )
                        GaugeCaption(stringResource(R.string.label_grade))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DataValue(
                        label = stringResource(R.string.label_altitude),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatAltitude(state.location.altitude.toFloat(), state.unitSystem) else "--",
                        valueSize = 15,
                    )
                    DataValue(
                        label = stringResource(R.string.label_max),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatSpeed(state.location.maxSpeedKmh, state.unitSystem) else "--",
                        valueSize = 15,
                    )
                    DataValue(
                        label = stringResource(R.string.label_distance),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatLongDistance(state.location.totalDistanceMeters, state.unitSystem) else "--",
                        valueSize = 15,
                    )
                    DataValue(
                        label = stringResource(R.string.label_total),
                        value = if (state.location.hasFix)
                            UnitFormatter.formatTotalDistance(state.location.totalOdometerMeters, state.unitSystem) else "--",
                        valueSize = 15,
                    )
                    DataValue(
                        label = stringResource(R.string.label_time),
                        value = formatElapsed(state.location.elapsedSeconds),
                        valueSize = 15,
                    )
                }
            }
        }
    }
}

internal fun formatElapsed(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}
