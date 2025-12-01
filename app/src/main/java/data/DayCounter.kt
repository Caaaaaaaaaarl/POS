package com.example.busolvepos.data

import android.content.Context

object DayCounter {
    private const val PREFS_NAME = "busolve_prefs"
    private const val KEY_DAY_NUMBER = "day_number"

    fun getNextDayNumber(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getInt(KEY_DAY_NUMBER, 0)
        val next = current + 1
        prefs.edit().putInt(KEY_DAY_NUMBER, next).apply()
        return next
    }

    fun getCurrentDayNumber(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_DAY_NUMBER, 0)
    }
}