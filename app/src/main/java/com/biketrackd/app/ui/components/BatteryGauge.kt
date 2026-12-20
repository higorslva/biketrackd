package com.biketrackd.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biketrackd.app.R
import com.biketrackd.app.ui.LocalFontScale
import com.biketrackd.app.ui.theme.ArcTrack
import com.biketrackd.app.ui.theme.SpeedLow
import com.biketrackd.app.ui.theme.WarningAmber
import com.biketrackd.app.ui.theme.WarningRed

private const val GAUGE_START = 135f
private const val GAUGE_SWEEP = 270f

@Composable
fun BatteryGauge(
    level: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp,
    valueSize: Int = 16,
    showPercentage: Boolean = true,
) {
    val localFontScale = LocalFontScale.current
    val gaugeColor = when {
        isCharging -> SpeedLow
        level <= 15 -> WarningRed
        level <= 40 -> WarningAmber
        else -> SpeedLow
    }
    val progress = if (level >= 0) (level / 100f).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 400),
        label = "batteryArc",
    )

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
                startAngle = GAUGE_START,
                sweepAngle = GAUGE_SWEEP,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )

            if (animatedProgress > 0.001f) {
                drawArc(
                    color = gaugeColor,
                    startAngle = GAUGE_START,
                    sweepAngle = GAUGE_SWEEP * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (showPercentage) {
                Text(
                    text = if (level < 0) "--" else "$level",
                    fontSize = (valueSize * localFontScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = gaugeColor,
                )
            }
            if (isCharging) {
                Icon(
                    painter = painterResource(R.drawable.ic_bolt),
                    contentDescription = stringResource(R.string.desc_charging),
                    tint = gaugeColor,
                    modifier = Modifier.size((valueSize * 0.8f).dp),
                )
            }
        }
    }
}
