package com.biketrackd.app.data

import android.content.Context

object AppsGridPreferences {
    private const val PREFS_NAME = "apps_grid_prefs"
    private const val KEY_SIZE = "grid_size"

    enum class GridSize(val minCellDp: Int, val iconDp: Int, val labelSp: Int) {
        SMALL(72, 40, 10),
        MEDIUM(96, 56, 11),
        LARGE(120, 76, 13),
        LARGER(150, 100, 15),
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun get(context: Context): GridSize {
        val ordinal = prefs(context).getInt(KEY_SIZE, GridSize.MEDIUM.ordinal)
        return GridSize.entries.getOrElse(ordinal) { GridSize.MEDIUM }
    }

    fun set(context: Context, size: GridSize) {
        prefs(context).edit().putInt(KEY_SIZE, size.ordinal).apply()
    }
}
