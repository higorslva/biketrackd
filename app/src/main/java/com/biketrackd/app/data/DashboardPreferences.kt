package com.biketrackd.app.data

import android.content.Context

object DashboardPreferences {
    private const val PREFS_NAME = "dashboard_prefs"
    private const val KEY_LAYOUT = "dashboard_layout"

    enum class Layout { STANDARD, CLUSTER }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun get(context: Context): Layout {
        val ordinal = prefs(context).getInt(KEY_LAYOUT, 0)
        return Layout.entries.getOrElse(ordinal) { Layout.STANDARD }
    }

    fun set(context: Context, layout: Layout) {
        prefs(context).edit().putInt(KEY_LAYOUT, layout.ordinal).apply()
    }
}
