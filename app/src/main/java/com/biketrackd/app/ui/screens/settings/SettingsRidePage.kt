package com.biketrackd.app.ui.screens.settings


import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biketrackd.app.R
import com.biketrackd.app.data.SpeedLimitPreferences
import com.biketrackd.app.data.AppDatabase
import com.biketrackd.app.data.PedalSession
import com.biketrackd.app.data.UnitFormatter
import com.biketrackd.app.data.UnitPreferences
import com.biketrackd.app.location.LocationRepository
import kotlinx.coroutines.launch
import com.biketrackd.app.ui.components.StepperRow

@Composable
fun SettingsRidePage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AppDatabase.getInstance(context).pedalSessionDao() }
    var unitSystem by remember { mutableStateOf(UnitPreferences.get(context)) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // === Session controls ===
        item {
            Button(
                onClick = {
                    val state = LocationRepository.state.value
                    if (!state.hasFix || state.elapsedSeconds < 5) {
                        Toast.makeText(context, context.getString(R.string.toast_no_session), Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    scope.launch {
                        val avgSpeed = if (state.elapsedSeconds > 0)
                            state.totalDistanceMeters / state.elapsedSeconds * 3.6f else 0f
                        dao.insert(
                            PedalSession(
                                timestamp = System.currentTimeMillis(),
                                totalDistance = state.totalDistanceMeters,
                                maxSpeed = state.maxSpeedKmh,
                                avgSpeed = avgSpeed,
                                durationSeconds = state.elapsedSeconds,
                                elevationGain = state.elevationGain,
                                elevationLoss = state.elevationLoss,
                                movingSeconds = state.movingSeconds,
                            )
                        )
                        LocationRepository.addToTotalOdometer(state.totalDistanceMeters)
                        Toast.makeText(context, context.getString(R.string.toast_session_saved), Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(stringResource(R.string.btn_save_session))
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            Button(
                onClick = {
                    LocationRepository.resetSession()
                    Toast.makeText(context, context.getString(R.string.toast_session_reset), Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Text(stringResource(R.string.btn_reset_session))
            }
        }

        // === Config section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_config),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        item {
            val currentMax by LocationRepository.maxSpeedArc.collectAsState()

            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StepperRow(
                        title = stringResource(R.string.label_max_speed),
                        valueText = UnitFormatter.formatSpeed(currentMax, unitSystem),
                        onDecrease = {
                            LocationRepository.setMaxSpeedArc((currentMax - 5f).coerceAtLeast(20f))
                        },
                        onIncrease = {
                            LocationRepository.setMaxSpeedArc((currentMax + 5f).coerceAtMost(100f))
                        },
                        decreaseEnabled = currentMax > 20f,
                        increaseEnabled = currentMax < 100f,
                    )
                }
            }
        }

        // === Speed limit warning section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            val limitEnabled = remember { mutableStateOf(SpeedLimitPreferences.isEnabled(context)) }
            val limitValue = remember { mutableStateOf(SpeedLimitPreferences.getLimit(context).toFloat()) }

            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.section_speed_limit),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.label_enable_warning),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Switch(
                            checked = limitEnabled.value,
                            onCheckedChange = { checked ->
                                limitEnabled.value = checked
                                SpeedLimitPreferences.setEnabled(context, checked)
                            },
                        )
                    }
                    if (limitEnabled.value) {
                        Spacer(modifier = Modifier.height(12.dp))
                        StepperRow(
                            title = stringResource(R.string.label_limit),
                            valueText = "${String.format("%.0f", UnitFormatter.speedKmhToUnit(limitValue.value, unitSystem))} ${UnitFormatter.speedUnit(unitSystem)}",
                            onDecrease = {
                                val newValue = (limitValue.value - 5f).coerceAtLeast(10f)
                                limitValue.value = newValue
                                SpeedLimitPreferences.setLimit(context, newValue.toInt())
                            },
                            onIncrease = {
                                val newValue = (limitValue.value + 5f).coerceAtMost(60f)
                                limitValue.value = newValue
                                SpeedLimitPreferences.setLimit(context, newValue.toInt())
                            },
                            decreaseEnabled = limitValue.value > 10f,
                            increaseEnabled = limitValue.value < 60f,
                        )
                    }
                }
            }
        }
    }
}
