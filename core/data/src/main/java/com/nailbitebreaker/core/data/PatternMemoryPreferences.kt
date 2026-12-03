package com.nailbitebreaker.core.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Shared preferences helper to persist Pattern Memory game stats.
 */
object PatternMemoryPreferences {
    private const val PREF_NAME = "pattern_memory_prefs"
    private const val KEY_HIGHEST_LEVEL = "highest_level"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getHighestLevel(context: Context): Int {
        return getPrefs(context).getInt(KEY_HIGHEST_LEVEL, 0)
    }

    fun saveHighestLevel(context: Context, level: Int): Boolean {
        val currentHighest = getHighestLevel(context)
        if (level > currentHighest) {
            getPrefs(context).edit().putInt(KEY_HIGHEST_LEVEL, level).apply()
            return true
        }
        return false
    }

    fun clear(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}
