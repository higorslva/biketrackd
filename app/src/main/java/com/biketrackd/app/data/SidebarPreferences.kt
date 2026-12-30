package com.biketrackd.app.data

import android.content.Context

object SidebarPreferences {
    private const val PREFS_NAME = "sidebar_prefs"
    private const val KEY_ALWAYS_VISIBLE = "always_visible"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isAlwaysVisible(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ALWAYS_VISIBLE, true)

    fun setAlwaysVisible(context: Context, visible: Boolean) {
        prefs(context).edit().putBoolean(KEY_ALWAYS_VISIBLE, visible).apply()
    }
}
