package com.biketrackd.app.headunit

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent

/**
 * Device admin receiver required so BikeTrackd can be set as the device owner
 * (adb shell dpm set-device-owner com.biketrackd.app/.headunit.HeadunitAdminReceiver)
 * and run in full kiosk mode.
 */
class HeadunitAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
    }
}
