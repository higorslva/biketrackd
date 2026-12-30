package com.biketrackd.app.ui.screens.settings

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.biketrackd.app.R
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.biketrackd.app.ui.components.SettingsActionRow
import com.biketrackd.app.ui.components.SettingsCard
import com.biketrackd.app.ui.components.SettingsToggleRow
import com.biketrackd.app.ui.components.StepperRow
import com.biketrackd.app.data.DeviceControlsPreferences
import com.biketrackd.app.headunit.DeviceControls
import com.biketrackd.app.headunit.HeadunitManager
import kotlinx.coroutines.delay

@Composable
fun SettingsDeviceControlsPage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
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
    var dndAccess by remember { mutableStateOf(DeviceControls.hasDndAccess(context)) }
    var dndEnabled by remember { mutableStateOf(DeviceControls.isDndOn(context)) }
    var autoDnd by remember { mutableStateOf(DeviceControlsPreferences.isAutoDndOnSession(context)) }
    var batteryIgnored by remember { mutableStateOf(DeviceControls.isIgnoringBatteryOptimizations(context)) }
    var hardening by remember { mutableStateOf(DeviceControlsPreferences.isKioskHardeningEnabled(context)) }
    var showRebootConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            autoBrightness = DeviceControls.isAutoBrightness(context)
            locationEnabled = DeviceControls.isLocationEnabled(context)
            dndAccess = DeviceControls.hasDndAccess(context)
            dndEnabled = DeviceControls.isDndOn(context)
            batteryIgnored = DeviceControls.isIgnoringBatteryOptimizations(context)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        if (!deviceOwner) {
            Text(
                text = stringResource(R.string.control_owner_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }

        // ---- Screen & brightness ----
        SettingsCard {
            StepperRow(
                title = stringResource(R.string.label_brightness),
                valueText = "$brightness%",
                onDecrease = {
                    brightness = (brightness - 5).coerceAtLeast(0)
                    DeviceControls.setBrightness(context, brightness)
                },
                onIncrease = {
                    brightness = (brightness + 5).coerceAtMost(100)
                    DeviceControls.setBrightness(context, brightness)
                },
                decreaseEnabled = brightness > 0,
                increaseEnabled = brightness < 100,
            )
            SettingsToggleRow(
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
            SettingsToggleRow(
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
        SettingsCard {
            StepperRow(
                title = stringResource(R.string.label_media_volume),
                valueText = "$mediaVolume / $mediaMax",
                onDecrease = {
                    mediaVolume = (mediaVolume - 1).coerceAtLeast(0)
                    DeviceControls.setMediaVolume(context, mediaVolume)
                },
                onIncrease = {
                    mediaVolume = (mediaVolume + 1).coerceAtMost(mediaMax)
                    DeviceControls.setMediaVolume(context, mediaVolume)
                },
                decreaseEnabled = mediaVolume > 0,
                increaseEnabled = mediaVolume < mediaMax,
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
        SettingsCard {
            SettingsToggleRow(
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
        SettingsCard {
            SettingsActionRow(
                title = stringResource(R.string.label_wifi),
                description = stringResource(R.string.label_wifi_desc),
                actionLabel = stringResource(R.string.btn_open),
                onAction = { DeviceControls.openWifiPanel(context) },
            )
            SettingsActionRow(
                title = stringResource(R.string.label_mobile_data),
                description = stringResource(R.string.label_mobile_data_desc),
                actionLabel = stringResource(R.string.btn_open),
                onAction = { DeviceControls.openInternetPanel(context) },
            )
            SettingsActionRow(
                title = stringResource(R.string.label_bluetooth),
                description = stringResource(R.string.label_bluetooth_desc),
                actionLabel = stringResource(R.string.btn_open),
                onAction = { DeviceControls.openBluetoothSettings(context) },
            )
            SettingsActionRow(
                title = stringResource(R.string.label_airplane),
                description = stringResource(R.string.label_airplane_desc),
                actionLabel = stringResource(R.string.btn_open),
                onAction = { DeviceControls.openAirplaneSettings(context) },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ---- Notifications & battery ----
        SettingsCard {
            SettingsToggleRow(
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
            SettingsToggleRow(
                title = stringResource(R.string.label_dnd_auto_session),
                description = stringResource(R.string.label_dnd_auto_session_desc),
                checked = autoDnd,
                onCheckedChange = { checked ->
                    autoDnd = checked
                    DeviceControlsPreferences.setAutoDndOnSession(context, checked)
                },
            )
            SettingsActionRow(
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
        SettingsCard {
            SettingsToggleRow(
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

