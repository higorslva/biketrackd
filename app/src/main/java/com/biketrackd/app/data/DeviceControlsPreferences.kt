package com.biketrackd.app.data

import android.content.Context

object DeviceControlsPreferences {
    private const val PREFS_NAME = "device_controls_prefs"
    private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
    private const val KEY_BRIGHTNESS = "brightness"
    private const val KEY_AUTO_DND_SESSION = "auto_dnd_session"
    private const val KEY_KIOSK_HARDENING = "kiosk_hardening"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isKeepScreenOn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_KEEP_SCREEN_ON, true)

    fun setKeepScreenOn(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_KEEP_SCREEN_ON, enabled).apply()
    }

    /** Brightness percentage (0..100), or -1 for the system default. */
    fun getBrightness(context: Context): Int =
        prefs(context).getInt(KEY_BRIGHTNESS, -1)

    fun setBrightness(context: Context, percent: Int) {
        prefs(context).edit().putInt(KEY_BRIGHTNESS, percent.coerceIn(0, 100)).apply()
    }

    fun isAutoDndOnSession(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_DND_SESSION, false)

    fun setAutoDndOnSession(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_DND_SESSION, enabled).apply()
    }

    fun isKioskHardeningEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_KIOSK_HARDENING, false)

    fun setKioskHardeningEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_KIOSK_HARDENING, enabled).apply()
    }
}
