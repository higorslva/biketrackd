package com.biketrackd.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biketrackd.app.R
import com.biketrackd.app.data.UnitFormatter
import com.biketrackd.app.data.UnitPreferences
import com.biketrackd.app.location.LocationState
import com.biketrackd.app.location.ThermalLevel
import com.biketrackd.app.ui.LocalFontScale
import com.biketrackd.app.ui.theme.ArcTrack
import com.biketrackd.app.ui.theme.GpsFix
import com.biketrackd.app.ui.theme.GpsNoFix
import com.biketrackd.app.ui.theme.GpsWeak
import com.biketrackd.app.ui.theme.SpeedLow
import com.biketrackd.app.ui.theme.WarningAmber
import com.biketrackd.app.ui.theme.WarningRed
import com.biketrackd.app.weather.WeatherData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal const val ARC_START = 135f
internal const val ARC_SWEEP = 270f

private const val SLOPE_MAX = 15f

val SegmentFont = FontFamily(Font(R.font.segment7standard))

data class DashboardState(
    val location: LocationState,
    val weather: WeatherData?,
    val thermalLevel: ThermalLevel,
    val batteryLevel: Int,
    val isBatteryCharging: Boolean,
    val wornCritical: Int,
    val maxSpeedArc: Float,
    val unitSystem: UnitPreferences.UnitSystem,
    val animatedSpeed: Float,
    val speedColor: Color,
    val showGearWarning: Boolean,
    val bikeLaneWarning: String?,
)

fun slopeColor(slope: Float): Color = when {
    slope > 5f -> WarningRed
    slope > 2f -> WarningAmber
    slope < -5f -> WarningRed
    slope < -2f -> WarningAmber
    else -> Color(0xFFB3B3B3)
}

@Composable
fun SpeedometerArc(
    speed: Float,
    hasFix: Boolean,
    maxSpeedArc: Float,
    speedColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 14.dp,
) {
    val progress = if (hasFix) (speed / maxSpeedArc).coerceIn(0f, 1f) else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 400),
        label = "arc",
    )

    Canvas(modifier = modifier) {
        val stroke = strokeWidth.toPx()
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(stroke / 2f, stroke / 2f)

        drawArc(
            color = ArcTrack,
            startAngle = ARC_START,
            sweepAngle = ARC_SWEEP,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )

        if (animatedProgress > 0.001f) {
            drawArc(
                color = speedColor,
                startAngle = ARC_START,
                sweepAngle = ARC_SWEEP * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}

/** Slope gauge with the zero point at the center of the arc. */
@Composable
fun SlopeGauge(
    slope: Float,
    hasFix: Boolean,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp,
    valueSize: Int = 16,
) {
    val localFontScale = LocalFontScale.current
    val gaugeColor = if (hasFix) slopeColor(slope) else MaterialTheme.colorScheme.onSurfaceVariant

    val fraction = if (hasFix) {
        ((slope + SLOPE_MAX) / (SLOPE_MAX * 2f)).coerceIn(0f, 1f)
    } else {
        0.5f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 400),
        label = "slopeArc",
    )

    val zeroAngle = ARC_START + ARC_SWEEP / 2f

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)

            drawArc(
                color = ArcTrack,
                startAngle = ARC_START,
                sweepAngle = ARC_SWEEP,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )

            if (hasFix) {
                val valueAngle = ARC_START + ARC_SWEEP * animatedFraction
                drawArc(
                    color = gaugeColor,
                    startAngle = minOf(zeroAngle, valueAngle),
                    sweepAngle = kotlin.math.abs(valueAngle - zeroAngle),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }

        Text(
            text = if (hasFix) "${if (slope > 0f) "+" else ""}${slope.toInt()}%" else "--",
            fontSize = (valueSize * localFontScale).sp,
            fontWeight = FontWeight.Bold,
            color = gaugeColor,
        )
    }
}

@Composable
fun WarningLight(
    color: Color,
    label: String,
    blinking: Boolean = false,
    isCritical: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val localFontScale = LocalFontScale.current
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(blinking) {
        if (blinking) {
            while (true) {
                visible = !visible
                kotlinx.coroutines.delay(500)
            }
        } else {
            visible = true
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        if (isCritical) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = label,
                tint = if (visible) color else Color.Transparent,
                modifier = Modifier.size(12.dp),
            )
        } else {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(
                    color = if (visible) color else Color.Transparent,
                    radius = size.width / 2f,
                )
            }
        }
        Text(
            text = label,
            fontSize = (7 * localFontScale).sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun DataValue(
    label: String,
    value: String,
    unit: String = "",
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    valueSize: Int = 16,
) {
    val localFontScale = LocalFontScale.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$value${if (unit.isNotEmpty()) " $unit" else ""}",
            fontSize = (valueSize * localFontScale).sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
        )
        Text(
            text = label,
            fontSize = (9 * localFontScale).sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun StatusStrip(
    state: DashboardState,
    modifier: Modifier = Modifier,
    warningsStartPadding: Dp = 0.dp,
) {
    val localFontScale = LocalFontScale.current
    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = warningsStartPadding),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WarningLight(
                color = when {
                    state.batteryLevel <= 15 -> WarningRed
                    state.batteryLevel <= 40 -> WarningAmber
                    else -> SpeedLow
                },
                label = "BAT",
                blinking = state.batteryLevel <= 15,
                isCritical = state.batteryLevel <= 15,
            )
            WarningLight(
                color = if (state.showGearWarning) WarningAmber else SpeedLow,
                label = "ENG",
            )
            WarningLight(
                color = when {
                    !state.location.hasFix -> GpsNoFix
                    state.location.speedKmh < 3f -> GpsWeak
                    else -> GpsFix
                },
                label = "GPS",
                blinking = !state.location.hasFix,
                isCritical = !state.location.hasFix,
            )
            WarningLight(
                color = when (state.thermalLevel) {
                    ThermalLevel.NORMAL, ThermalLevel.UNKNOWN -> SpeedLow
                    ThermalLevel.WARM -> WarningAmber
                    ThermalLevel.MODERATE, ThermalLevel.HOT, ThermalLevel.CRITICAL -> WarningRed
                },
                label = "TMP",
                blinking = state.thermalLevel in listOf(
                    ThermalLevel.MODERATE, ThermalLevel.HOT, ThermalLevel.CRITICAL
                ),
                isCritical = state.thermalLevel in listOf(
                    ThermalLevel.MODERATE, ThermalLevel.HOT, ThermalLevel.CRITICAL
                ),
            )
            if (state.wornCritical > 0) {
                WarningLight(
                    color = WarningRed,
                    label = "MR",
                    blinking = true,
                    isCritical = true,
                )
            }
        }

        Text(
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Center),
        )

        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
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
}

@Composable
internal fun SpeedGauge(
    state: DashboardState,
    size: Dp,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 14.dp,
) {
    val localFontScale = LocalFontScale.current
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        SpeedometerArc(
            speed = state.animatedSpeed,
            hasFix = state.location.hasFix,
            maxSpeedArc = state.maxSpeedArc,
            speedColor = state.speedColor,
            modifier = Modifier.fillMaxSize(),
            strokeWidth = strokeWidth,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (state.location.hasFix) String.format("%.0f", state.animatedSpeed) else "--",
                fontSize = (72 * localFontScale).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = SegmentFont,
                color = state.speedColor,
                letterSpacing = (-2).sp,
            )
            Text(
                text = UnitFormatter.speedUnit(state.unitSystem),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.bikeLaneWarning?.let { warning ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = WarningRed,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = warning,
                        fontSize = (9 * localFontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = WarningRed,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ClockChip(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun weatherIconPainter(code: Int): Painter = when (code) {
    0 -> painterResource(R.drawable.ic_weather_clear)
    in 1..3 -> painterResource(R.drawable.ic_weather_cloudy)
    in 45..48 -> painterResource(R.drawable.ic_weather_cloudy)
    in 51..55 -> painterResource(R.drawable.ic_weather_rain)
    in 61..65 -> painterResource(R.drawable.ic_weather_rain)
    in 71..77 -> painterResource(R.drawable.ic_weather_snow)
    in 80..82 -> painterResource(R.drawable.ic_weather_rain)
    in 95..99 -> painterResource(R.drawable.ic_weather_storm)
    else -> painterResource(R.drawable.ic_weather_clear)
}
