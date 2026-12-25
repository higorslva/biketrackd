package com.biketrackd.app.headunit

import android.app.Activity
import android.app.ActivityManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.provider.Settings
import com.biketrackd.app.MainActivity

/**
 * Helpers for the headunit mode: kiosk (lock task) and home-app role.
 */
object HeadunitManager {

    fun adminComponent(context: Context): ComponentName =
        ComponentName(context, HeadunitAdminReceiver::class.java)

    private fun devicePolicy(context: Context): DevicePolicyManager? =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager

    fun isDeviceOwner(context: Context): Boolean {
        val dpm = devicePolicy(context) ?: return false
        return dpm.isDeviceOwnerApp(context.packageName)
    }

    fun isKioskActive(context: Context): Boolean {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return false
        return am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
    }

    /**
     * Locks the screen to BikeTrackd. With device owner it is a silent,
     * unescapable kiosk; otherwise Android asks the user to pin the screen.
     */
    fun enterKiosk(activity: Activity) {
        val dpm = devicePolicy(activity)
        if (dpm != null && dpm.isDeviceOwnerApp(activity.packageName)) {
            val admin = adminComponent(activity)
            dpm.setLockTaskPackages(admin, arrayOf(activity.packageName))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                dpm.setLockTaskFeatures(admin, DevicePolicyManager.LOCK_TASK_FEATURE_NONE)
            }
            if (com.biketrackd.app.data.DeviceControlsPreferences.isKioskHardeningEnabled(activity)) {
                DeviceControls.applyHardening(activity)
            }
        }
        activity.startLockTask()
    }

    fun exitKiosk(activity: Activity) {
        if (isDeviceOwner(activity)) {
            DeviceControls.clearHardening(activity)
        }
        try {
            activity.stopLockTask()
        } catch (_: Exception) {
        }
    }

    /**
     * Opens another app. In kiosk mode the lock task is released first so the
     * app is allowed to start; [com.biketrackd.app.MainActivity] re-enters kiosk
     * in onResume when the user comes back.
     */
    fun launchApp(activity: Activity, packageName: String): Boolean {
        val launchIntent = activity.packageManager.getLaunchIntentForPackage(packageName)
            ?: return false
        if (isKioskActive(activity)) {
            try {
                activity.stopLockTask()
            } catch (_: Exception) {
            }
        }
        return try {
            activity.startActivity(launchIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Makes BikeTrackd the default home app without the system chooser.
     * Returns false when the app is not the device owner (the user then has
     * to pick it in the Android home settings).
     */
    fun setAsHome(context: Context): Boolean {
        val dpm = devicePolicy(context) ?: return false
        if (!dpm.isDeviceOwnerApp(context.packageName)) return false
        val homeFilter = IntentFilter(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addCategory(Intent.CATEGORY_DEFAULT)
        }
        dpm.addPersistentPreferredActivity(
            adminComponent(context),
            homeFilter,
            ComponentName(context, MainActivity::class.java),
        )
        return true
    }

    /** Removes the forced home preference set by [setAsHome]. */
    fun restoreSystemHome(context: Context): Boolean {
        val dpm = devicePolicy(context) ?: return false
        if (!dpm.isDeviceOwnerApp(context.packageName)) return false
        dpm.clearPackagePersistentPreferredActivities(adminComponent(context), context.packageName)
        return true
    }

    fun openHomeSettings(context: Context) {
        DeviceControls.launchExternal(context, Intent(Settings.ACTION_HOME_SETTINGS))
    }

    fun openSystemSettings(context: Context) {
        DeviceControls.launchExternal(context, Intent(Settings.ACTION_SETTINGS))
    }
}
