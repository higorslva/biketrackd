package com.biketrackd.app.ui.components

import android.Manifest
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biketrackd.app.R
import com.biketrackd.app.data.DeviceControlsPreferences
import com.biketrackd.app.headunit.DeviceControls
import com.biketrackd.app.headunit.HeadunitManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun DeviceControlsSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val deviceOwner = remember { DeviceControls.isDeviceOwner(context) }

    var brightness by remember {
        val saved = DeviceControlsPreferences.getBrightness(context)
        mutableStateOf(if (saved >= 0) saved else DeviceControls.getSystemBrightnessPercent(context))
    }
    var autoBrightness by remember { mutableStateOf(DeviceControls.isAutoBrightness(context)) }
    var keepScreenOn by remember { mutableStateOf(DeviceControlsPreferences.isKeepScreenOn(context)) }
    var mediaVolume by remember { mutableIntStateOf(DeviceControls.getMediaVolume(context)) }
    val mediaMax = remember { DeviceControls.getMediaMaxVolume(context) }
    var locationEnabled by remember { mutableStateOf(DeviceControls.isLocationEnabled(context)) }
    var wifiEnabled by remember { mutableStateOf(DeviceControls.isWifiEnabled(context)) }
    var bluetoothEnabled by remember { mutableStateOf(DeviceControls.isBluetoothEnabled(context)) }
    var airplaneMode by remember { mutableStateOf(DeviceControls.isAirplaneMode(context)) }
    var dndAccess by remember { mutableStateOf(DeviceControls.hasDndAccess(context)) }
    var dndEnabled by remember { mutableStateOf(DeviceControls.isDndOn(context)) }
    var autoDnd by remember { mutableStateOf(DeviceControlsPreferences.isAutoDndOnSession(context)) }
    var batteryIgnored by remember { mutableStateOf(DeviceControls.isIgnoringBatteryOptimizations(context)) }
    var hardening by remember { mutableStateOf(DeviceControlsPreferences.isKioskHardeningEnabled(context)) }
    var showRebootConfirm by remember { mutableStateOf(false) }
    var pendingBluetoothToggle by remember { mutableStateOf<Boolean?>(null) }

    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val wanted = pendingBluetoothToggle
        pendingBluetoothToggle = null
        if (granted && wanted != null) {
            scope.launch {
                if (!DeviceControls.trySetBluetoothEnabled(context, wanted)) {
                    DeviceControls.openBluetoothSettings(context)
                } else {
                    delay(900)
                    bluetoothEnabled = DeviceControls.isBluetoothEnabled(context)
                    if (bluetoothEnabled != wanted) DeviceControls.openBluetoothSettings(context)
                }
            }
        } else if (!granted) {
            DeviceControls.openBluetoothSettings(context)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            autoBrightness = DeviceControls.isAutoBrightness(context)
            locationEnabled = DeviceControls.isLocationEnabled(context)
            wifiEnabled = DeviceControls.isWifiEnabled(context)
            bluetoothEnabled = DeviceControls.isBluetoothEnabled(context)
            airplaneMode = DeviceControls.isAirplaneMode(context)
            dndAccess = DeviceControls.hasDndAccess(context)
            dndEnabled = DeviceControls.isDndOn(context)
            batteryIgnored = DeviceControls.isIgnoringBatteryOptimizations(context)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (!deviceOwner) {
            Text(
                text = stringResource(R.string.control_owner_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }

        // ---- Screen & brightness ----
        DeviceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_brightness),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "$brightness%",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Slider(
                value = brightness.toFloat(),
                onValueChange = { brightness = it.roundToInt() },
                onValueChangeFinished = { DeviceControls.setBrightness(context, brightness) },
                valueRange = 0f..100f,
                modifier = Modifier.fillMaxWidth(),
            )
            ToggleControlRow(
                title = stringResource(R.string.label_brightness_auto),
                description = stringResource(R.string.label_brightness_auto_desc),
                checked = autoBrightness,
                enabled = deviceOwner,
                onCheckedChange = { checked ->
                    if (DeviceControls.setAutoBrightness(context, checked)) {
                        autoBrightness = checked
                    }
                },
            )
            ToggleControlRow(
                title = stringResource(R.string.label_keep_screen_on),
                description = stringResource(R.string.label_keep_screen_on_desc),
                checked = keepScreenOn,
                onCheckedChange = { checked ->
                    keepScreenOn = checked
                    DeviceControlsPreferences.setKeepScreenOn(context, checked)
                    (context as? Activity)?.let { DeviceControls.applyKeepScreenOn(it, checked) }
                },
            )
            if (deviceOwner) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { DeviceControls.sleep(context) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Text(stringResource(R.string.btn_screen_off))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ---- Audio ----
        DeviceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_media_volume),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "$mediaVolume / $mediaMax",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Slider(
                value = mediaVolume.toFloat(),
                onValueChange = { mediaVolume = it.roundToInt() },
                onValueChangeFinished = { DeviceControls.setMediaVolume(context, mediaVolume) },
                valueRange = 0f..mediaMax.coerceAtLeast(1).toFloat(),
                steps = (mediaMax - 1).coerceAtLeast(0),
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = {
                if (mediaVolume > 0) {
                    DeviceControls.setMediaVolume(context, 0)
                    mediaVolume = 0
                } else {
                    val target = (mediaMax / 2).coerceAtLeast(1)
                    DeviceControls.setMediaVolume(context, target)
                    mediaVolume = DeviceControls.getMediaVolume(context)
                }
            }) {
                Text(stringResource(if (mediaVolume == 0) R.string.btn_unmute else R.string.btn_mute))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ---- Location ----
        DeviceCard {
            ToggleControlRow(
                title = stringResource(R.string.label_location_toggle),
                description = stringResource(R.string.label_location_toggle_desc),
                checked = locationEnabled,
                onCheckedChange = { checked ->
                    if (DeviceControls.setLocationEnabled(context, checked)) {
                        locationEnabled = checked
                    } else {
                        DeviceControls.openLocationSettings(context)
                    }
                },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ---- Connectivity ----
        DeviceCard {
            ToggleControlRow(
                title = stringResource(R.string.label_wifi),
                description = stringResource(R.string.label_wifi_desc),
                checked = wifiEnabled,
                onCheckedChange = { checked ->
                    scope.launch {
                        if (!DeviceControls.trySetWifiEnabled(context, checked)) {
                            DeviceControls.openWifiPanel(context)
                        } else {
                            delay(900)
                            wifiEnabled = DeviceControls.isWifiEnabled(context)
                            if (wifiEnabled != checked) DeviceControls.openWifiPanel(context)
                        }
                    }
                },
            )
            ActionControlRow(
                title = stringResource(R.string.label_mobile_data),
                description = stringResource(R.string.label_mobile_data_desc),
                actionLabel = stringResource(R.string.btn_open),
                onAction = { DeviceControls.openInternetPanel(context) },
            )
            ToggleControlRow(
                title = stringResource(R.string.label_bluetooth),
                description = stringResource(R.string.label_bluetooth_desc),
                checked = bluetoothEnabled,
                onCheckedChange = { checked ->
                    if (DeviceControls.hasBluetoothPermission(context)) {
                        scope.launch {
                            if (!DeviceControls.trySetBluetoothEnabled(context, checked)) {
                                DeviceControls.openBluetoothSettings(context)
                            } else {
                                delay(900)
                                bluetoothEnabled = DeviceControls.isBluetoothEnabled(context)
                                if (bluetoothEnabled != checked) DeviceControls.openBluetoothSettings(context)
                            }
                        }
                    } else {
                        pendingBluetoothToggle = checked
                        bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    }
                },
            )
            ToggleControlRow(
                title = stringResource(R.string.label_airplane),
                description = stringResource(R.string.label_airplane_desc),
                checked = airplaneMode,
                onCheckedChange = { checked ->
                    scope.launch {
                        if (!DeviceControls.trySetAirplaneMode(context, checked)) {
                            DeviceControls.openAirplaneSettings(context)
                        } else {
                            delay(1200)
                            airplaneMode = DeviceControls.isAirplaneMode(context)
                            if (airplaneMode != checked) DeviceControls.openAirplaneSettings(context)
                        }
                    }
                },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ---- Notifications & battery ----
        DeviceCard {
            ToggleControlRow(
                title = stringResource(R.string.label_dnd),
                description = stringResource(R.string.label_dnd_desc),
                checked = dndEnabled,
                onCheckedChange = { checked ->
                    if (!dndAccess) {
                        DeviceControls.openDndAccessSettings(context)
                    } else if (DeviceControls.setDnd(context, checked)) {
                        dndEnabled = checked
                    }
                },
            )
            if (!dndAccess) {
                TextButton(onClick = { DeviceControls.openDndAccessSettings(context) }) {
                    Text(stringResource(R.string.btn_grant_access))
                }
            }
            ToggleControlRow(
                title = stringResource(R.string.label_dnd_auto_session),
                description = stringResource(R.string.label_dnd_auto_session_desc),
                checked = autoDnd,
                onCheckedChange = { checked ->
                    autoDnd = checked
                    DeviceControlsPreferences.setAutoDndOnSession(context, checked)
                },
            )
            ActionControlRow(
                title = stringResource(R.string.label_battery_opt),
                description = stringResource(
                    if (batteryIgnored) R.string.label_battery_opt_ignored
                    else R.string.label_battery_opt_active,
                ),
                actionLabel = stringResource(
                    if (batteryIgnored) R.string.btn_open else R.string.btn_battery_ignore,
                ),
                onAction = {
                    if (batteryIgnored) {
                        DeviceControls.openBatteryOptimizationSettings(context)
                    } else {
                        DeviceControls.requestIgnoreBatteryOptimization(context)
                    }
                },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ---- Kiosk hardening ----
        DeviceCard {
            ToggleControlRow(
                title = stringResource(R.string.label_kiosk_hardening),
                description = stringResource(R.string.label_kiosk_hardening_desc),
                checked = hardening,
                enabled = deviceOwner,
                onCheckedChange = { checked ->
                    hardening = checked
                    DeviceControlsPreferences.setKioskHardeningEnabled(context, checked)
                    if (HeadunitManager.isKioskActive(context)) {
                        if (checked) DeviceControls.applyHardening(context)
                        else DeviceControls.clearHardening(context)
                    }
                },
            )
            if (!deviceOwner) {
                Text(
                    text = stringResource(R.string.label_hardening_not_owner),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    DeviceControls.clearHardening(context)
                    DeviceControlsPreferences.setKioskHardeningEnabled(context, false)
                    hardening = false
                },
                enabled = deviceOwner,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Text(stringResource(R.string.btn_clear_restrictions))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { showRebootConfirm = true },
                enabled = deviceOwner,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Text(stringResource(R.string.btn_reboot))
            }
        }
    }

    if (showRebootConfirm) {
        AlertDialog(
            onDismissRequest = { showRebootConfirm = false },
            title = { Text(stringResource(R.string.dialog_reboot_title)) },
            text = { Text(stringResource(R.string.dialog_reboot_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showRebootConfirm = false
                    DeviceControls.reboot(context)
                }) { Text(stringResource(R.string.btn_reboot_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showRebootConfirm = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@Composable
private fun DeviceCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun ToggleControlRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun ActionControlRow(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = onAction) {
            Text(actionLabel)
        }
    }
}
