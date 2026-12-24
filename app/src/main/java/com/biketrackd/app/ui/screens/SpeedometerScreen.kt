package com.biketrackd.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.biketrackd.app.R
import com.biketrackd.app.data.DashboardPreferences
import com.biketrackd.app.data.SpeedLimitPreferences
import com.biketrackd.app.data.UnitFormatter
import com.biketrackd.app.data.UnitPreferences
import com.biketrackd.app.location.DeviceThermalManager
import com.biketrackd.app.location.LocationRepository
import com.biketrackd.app.ui.components.DashboardCluster
import com.biketrackd.app.ui.components.DashboardStandard
import com.biketrackd.app.ui.components.DashboardState
import com.biketrackd.app.ui.theme.SpeedHigh
import com.biketrackd.app.ui.theme.SpeedLow
import com.biketrackd.app.ui.theme.SpeedMedium
import com.biketrackd.app.ui.theme.TextSecondary
import com.biketrackd.app.ui.theme.WarningRed
import com.biketrackd.app.weather.WeatherRepository

@Composable
fun SpeedometerScreen(
    batteryLevel: Int = -1,
    isBatteryCharging: Boolean = false,
    wornCritical: Int = 0,
    modifier: Modifier = Modifier,
) {
    val state by LocationRepository.state.collectAsState()
    val weather by WeatherRepository.weather.collectAsState()
    val thermalLevel by DeviceThermalManager.thermalLevel.collectAsState()
    val maxSpeedArc by LocationRepository.maxSpeedArc.collectAsState()

    val context = LocalContext.current
    val unitSystem = UnitPreferences.get(context)
    var layout by remember { mutableStateOf(DashboardPreferences.get(context)) }

    val speed = if (state.hasFix) state.speedKmh else -1f
    val animatedSpeed by animateFloatAsState(
        targetValue = if (speed >= 0) speed else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "speed",
    )

    val speedLimitEnabled = SpeedLimitPreferences.isEnabled(context)
    val speedLimit = SpeedLimitPreferences.getLimit(context)
    val speedLimitExceeded = speedLimitEnabled && state.hasFix && animatedSpeed > speedLimit

    val speedProgress = if (state.hasFix && maxSpeedArc > 0f)
        (animatedSpeed / maxSpeedArc).coerceIn(0f, 1f) else 0f
    val speedColor = when {
        speedLimitExceeded -> WarningRed
        !state.hasFix -> TextSecondary
        speedProgress < 0.4f -> SpeedLow
        speedProgress < 0.7f -> SpeedMedium
        else -> SpeedHigh
    }

    val isMoving = state.speedKmh >= 3f
    val showGearWarning = !state.isSessionActive && isMoving && state.hasFix

    val bikeLaneWarning = if (speedLimitExceeded) {
        stringResource(
            R.string.warning_speed_limit,
            UnitFormatter.speedKmhToUnit(speedLimit.toFloat(), unitSystem).toInt(),
            UnitFormatter.speedUnit(unitSystem),
        )
    } else {
        null
    }

    val dashboardState = DashboardState(
        location = state,
        weather = weather,
        thermalLevel = thermalLevel,
        batteryLevel = batteryLevel,
        isBatteryCharging = isBatteryCharging,
        wornCritical = wornCritical,
        maxSpeedArc = maxSpeedArc,
        unitSystem = unitSystem,
        animatedSpeed = animatedSpeed,
        speedColor = speedColor,
        showGearWarning = showGearWarning,
        bikeLaneWarning = bikeLaneWarning,
    )

    when (layout) {
        DashboardPreferences.Layout.STANDARD -> DashboardStandard(dashboardState, modifier)
        DashboardPreferences.Layout.CLUSTER -> DashboardCluster(dashboardState, modifier)
    }
}
