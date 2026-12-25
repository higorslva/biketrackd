package com.biketrackd.app.headunit

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.app.admin.DevicePolicyManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.PowerManager
import android.os.UserManager
import android.provider.Settings
import android.view.WindowManager
import com.biketrackd.app.data.DeviceControlsPreferences

/**
 * Device-level controls for the headunit mode: brightness, volume, connectivity,
 * location, DND, battery optimization and kiosk hardening.
 *
 * Silent toggles are attempted first where the platform allows it; otherwise
 * the callers fall back to the matching system panel/screen.
 */
object DeviceControls {

    private fun devicePolicy(context: Context): DevicePolicyManager? =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager

    private fun isOwner(context: Context): Boolean =
        HeadunitManager.isDeviceOwner(context)

    fun isDeviceOwner(context: Context): Boolean = isOwner(context)

    fun hasWriteSecureSettings(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Starts an external activity. In kiosk mode the lock task is paused first so
     * the system UI is allowed to open; MainActivity re-enters kiosk on resume.
     */
    fun launchExternal(context: Context, intent: Intent): Boolean {
        val activity = context as? Activity
        if (activity != null && HeadunitManager.isKioskActive(activity)) {
            try {
                activity.stopLockTask()
            } catch (_: Exception) {
            }
        }
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) {
            false
        }
    }

    // ---------- Screen & brightness ----------

    fun getSystemBrightnessPercent(context: Context): Int {
        val value = try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        } catch (_: Exception) {
            128
        }
        return (value.coerceIn(0, 255) * 100f / 255f).toInt()
    }

    fun applyWindowBrightness(activity: Activity, percent: Int) {
        try {
            val attrs = activity.window.attributes
            attrs.screenBrightness = if (percent < 0) {
                WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            } else {
                (percent.coerceIn(0, 100) / 100f).coerceAtLeast(0.01f)
            }
            activity.window.attributes = attrs
        } catch (_: Exception) {
        }
    }

    fun setBrightness(context: Context, percent: Int) {
        val value = percent.coerceIn(0, 100)
        DeviceControlsPreferences.setBrightness(context, value)
        (context as? Activity)?.let { applyWindowBrightness(it, value) }
        if (isOwner(context)) {
            try {
                val dpm = devicePolicy(context) ?: return
                val admin = HeadunitManager.adminComponent(context)
                dpm.setSystemSetting(admin, Settings.System.SCREEN_BRIGHTNESS_MODE, "0")
                dpm.setSystemSetting(
                    admin,
                    Settings.System.SCREEN_BRIGHTNESS,
                    (value * 255 / 100).coerceIn(1, 255).toString(),
                )
            } catch (_: Exception) {
            }
        }
    }

    fun isAutoBrightness(context: Context): Boolean = try {
        Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, 0) ==
            Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
    } catch (_: Exception) {
        false
    }

    fun setAutoBrightness(context: Context, enabled: Boolean): Boolean {
        if (!isOwner(context)) return false
        return try {
            val dpm = devicePolicy(context) ?: return false
            dpm.setSystemSetting(
                HeadunitManager.adminComponent(context),
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                if (enabled) {
                    Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC.toString()
                } else {
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL.toString()
                },
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun applyKeepScreenOn(activity: Activity, enabled: Boolean) {
        try {
            if (enabled) {
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        } catch (_: Exception) {
        }
    }

    fun sleep(context: Context): Boolean {
        if (!isOwner(context)) return false
        return try {
            devicePolicy(context)?.lockNow()
            true
        } catch (_: Exception) {
            false
        }
    }

    // ---------- Audio ----------

    private fun audioManager(context: Context): AudioManager? =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    fun getMediaVolume(context: Context): Int =
        audioManager(context)?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0

    fun getMediaMaxVolume(context: Context): Int =
        audioManager(context)?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 0

    fun setMediaVolume(context: Context, index: Int) {
        try {
            val am = audioManager(context) ?: return
            am.setStreamVolume(AudioManager.STREAM_MUSIC, index.coerceIn(0, getMediaMaxVolume(context)), 0)
        } catch (_: Exception) {
        }
    }

    // ---------- Location ----------

    fun isLocationEnabled(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                lm?.isLocationEnabled ?: false
            } else {
                Settings.Secure.getInt(context.contentResolver, Settings.Secure.LOCATION_MODE, 0) != 0
            }
        } catch (_: Exception) {
            false
        }
    }

    fun setLocationEnabled(context: Context, enabled: Boolean): Boolean {
        if (!isOwner(context) || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        return try {
            val dpm = devicePolicy(context) ?: return false
            dpm.setLocationEnabled(HeadunitManager.adminComponent(context), enabled)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openLocationSettings(context: Context) {
        launchExternal(context, Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
    }

    // ---------- Wi-Fi / mobile data / airplane ----------

    private fun wifiManager(context: Context): WifiManager? =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    fun isWifiEnabled(context: Context): Boolean = try {
        wifiManager(context)?.isWifiEnabled ?: false
    } catch (_: Exception) {
        false
    }

    @Suppress("DEPRECATION")
    fun trySetWifiEnabled(context: Context, enabled: Boolean): Boolean {
        return try {
            val wm = wifiManager(context) ?: return false
            wm.setWifiEnabled(enabled)
        } catch (_: Exception) {
            false
        }
    }

    fun openWifiPanel(context: Context) {
        val started = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                launchExternal(context, Intent(Settings.Panel.ACTION_WIFI))
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
        if (!started) {
            launchExternal(context, Intent(Settings.ACTION_WIFI_SETTINGS))
        }
    }

    fun openInternetPanel(context: Context) {
        val started = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                launchExternal(context, Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
        if (!started) {
            launchExternal(context, Intent(Settings.ACTION_WIRELESS_SETTINGS))
        }
    }

    fun isAirplaneMode(context: Context): Boolean = try {
        Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
    } catch (_: Exception) {
        false
    }

    fun trySetAirplaneMode(context: Context, enabled: Boolean): Boolean {
        val value = if (enabled) 1 else 0
        val ok = try {
            if (isOwner(context)) {
                devicePolicy(context)?.setGlobalSetting(
                    HeadunitManager.adminComponent(context),
                    Settings.Global.AIRPLANE_MODE_ON,
                    value.toString(),
                )
                true
            } else if (hasWriteSecureSettings(context)) {
                Settings.Global.putInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, value)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
        if (!ok) return false
        try {
            context.sendBroadcast(
                Intent(Intent.ACTION_AIRPLANE_MODE_CHANGED).putExtra("state", enabled),
            )
        } catch (_: Exception) {
        }
        return true
    }

    fun openAirplaneSettings(context: Context) {
        launchExternal(context, Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
    }

    // ---------- Bluetooth ----------

    fun hasBluetoothPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    private fun bluetoothAdapter(context: Context) =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    fun isBluetoothEnabled(context: Context): Boolean {
        if (!hasBluetoothPermission(context)) return false
        return try {
            bluetoothAdapter(context)?.isEnabled ?: false
        } catch (_: Exception) {
            false
        }
    }

    @Suppress("DEPRECATION")
    fun trySetBluetoothEnabled(context: Context, enabled: Boolean): Boolean {
        if (!hasBluetoothPermission(context)) return false
        return try {
            val adapter = bluetoothAdapter(context) ?: return false
            if (enabled) adapter.enable() else adapter.disable()
        } catch (_: Exception) {
            false
        }
    }

    fun openBluetoothSettings(context: Context) {
        launchExternal(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    // ---------- Do not disturb ----------

    private fun notificationManager(context: Context): NotificationManager? =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    fun hasDndAccess(context: Context): Boolean = try {
        notificationManager(context)?.isNotificationPolicyAccessGranted ?: false
    } catch (_: Exception) {
        false
    }

    fun isDndOn(context: Context): Boolean = try {
        (notificationManager(context)?.currentInterruptionFilter
            ?: NotificationManager.INTERRUPTION_FILTER_ALL) != NotificationManager.INTERRUPTION_FILTER_ALL
    } catch (_: Exception) {
        false
    }

    fun setDnd(context: Context, enabled: Boolean): Boolean {
        if (!hasDndAccess(context)) return false
        return try {
            val nm = notificationManager(context) ?: return false
            val filter = if (enabled) {
                NotificationManager.INTERRUPTION_FILTER_NONE
            } else {
                NotificationManager.INTERRUPTION_FILTER_ALL
            }
            nm.setInterruptionFilter(filter)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openDndAccessSettings(context: Context) {
        launchExternal(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
    }

    // ---------- Battery optimization ----------

    fun isIgnoringBatteryOptimizations(context: Context): Boolean = try {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    } catch (_: Exception) {
        false
    }

    fun requestIgnoreBatteryOptimization(context: Context) {
        val started = try {
            launchExternal(
                context,
                Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}"),
                ),
            )
        } catch (_: Exception) {
            false
        }
        if (!started) openBatteryOptimizationSettings(context)
    }

    fun openBatteryOptimizationSettings(context: Context) {
        launchExternal(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }

    // ---------- Kiosk hardening (device owner) ----------

    private val HARDENING_RESTRICTIONS = listOf(
        UserManager.DISALLOW_SYSTEM_ERROR_DIALOGS,
        UserManager.DISALLOW_SAFE_BOOT,
        UserManager.DISALLOW_APPS_CONTROL,
        UserManager.DISALLOW_UNINSTALL_APPS,
        UserManager.DISALLOW_ADD_USER,
        UserManager.DISALLOW_REMOVE_USER,
        UserManager.DISALLOW_OUTGOING_CALLS,
        UserManager.DISALLOW_SMS,
        UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA,
        UserManager.DISALLOW_WIFI_TETHERING,
        UserManager.DISALLOW_WIFI_DIRECT,
    )

    fun applyHardening(context: Context) {
        if (!isOwner(context)) return
        val dpm = devicePolicy(context) ?: return
        val admin = HeadunitManager.adminComponent(context)
        for (restriction in HARDENING_RESTRICTIONS) {
            try {
                dpm.addUserRestriction(admin, restriction)
            } catch (_: Exception) {
            }
        }
        try {
            dpm.setStatusBarDisabled(admin, true)
        } catch (_: Exception) {
        }
        try {
            dpm.setKeyguardDisabled(admin, true)
        } catch (_: Exception) {
        }
        grantRuntimePermissions(context)
    }

    fun clearHardening(context: Context) {
        if (!isOwner(context)) return
        val dpm = devicePolicy(context) ?: return
        val admin = HeadunitManager.adminComponent(context)
        for (restriction in HARDENING_RESTRICTIONS) {
            try {
                dpm.clearUserRestriction(admin, restriction)
            } catch (_: Exception) {
            }
        }
        try {
            dpm.setStatusBarDisabled(admin, false)
        } catch (_: Exception) {
        }
        try {
            dpm.setKeyguardDisabled(admin, false)
        } catch (_: Exception) {
        }
    }

    private fun grantRuntimePermissions(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        val dpm = devicePolicy(context) ?: return
        if (!dpm.isDeviceOwnerApp(context.packageName)) return
        val admin = HeadunitManager.adminComponent(context)
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        for (permission in permissions) {
            try {
                dpm.setPermissionGrantState(
                    admin,
                    context.packageName,
                    permission,
                    DevicePolicyManager.PERMISSION_GRANT_STATE_GRANTED,
                )
            } catch (_: Exception) {
            }
        }
    }

    fun reboot(context: Context): Boolean {
        if (!isOwner(context) || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        return try {
            devicePolicy(context)?.reboot(HeadunitManager.adminComponent(context))
            true
        } catch (_: Exception) {
            false
        }
    }
}
