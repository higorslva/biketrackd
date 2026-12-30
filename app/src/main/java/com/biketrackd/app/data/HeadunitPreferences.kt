package com.biketrackd.app.data

import android.content.Context

object HeadunitPreferences {
    private const val PREFS_NAME = "headunit_prefs"
    private const val KEY_KIOSK_ENABLED = "kiosk_enabled"
    private const val KEY_LAST_BIKE_ID = "last_bike_id"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isKioskEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_KIOSK_ENABLED, false)

    fun setKioskEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_KIOSK_ENABLED, enabled).apply()
    }

    fun getLastBikeId(context: Context): Long? {
        val id = prefs(context).getLong(KEY_LAST_BIKE_ID, 0L)
        return if (id > 0L) id else null
    }

    fun setLastBikeId(context: Context, bikeId: Long?) {
        prefs(context).edit().apply {
            if (bikeId == null || bikeId <= 0L) remove(KEY_LAST_BIKE_ID) else putLong(KEY_LAST_BIKE_ID, bikeId)
        }.apply()
    }
}
