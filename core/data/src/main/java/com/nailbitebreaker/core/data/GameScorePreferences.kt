package com.nailbitebreaker.core.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Centralized preferences helper to persist game scores, last played scores,
 * highest scores, and game histories for all distraction games.
 */
object GameScorePreferences {
    const val PREF_NAME = "game_scores_prefs"

    const val GAME_REACTION_TAP = "reaction_tap"
    const val GAME_PATTERN_MEMORY = "pattern_memory"
    const val GAME_FINGER_TAPPING = "finger_tapping"

    val ALL_GAMES = listOf(
        GAME_REACTION_TAP to "Reaction Tap",
        GAME_PATTERN_MEMORY to "Pattern Memory",
        GAME_FINGER_TAPPING to "Finger Tapping"
    )

    data class GameRecord(
        val gameId: String,
        val score: Int,
        val timestamp: Long = System.currentTimeMillis()
    ) {
        val formattedDate: String
            get() {
                val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                return sdf.format(Date(timestamp))
            }
    }

    data class GameStats(
        val gameId: String,
        val lastScore: Int = 0,
        val highScore: Int = 0,
        val totalGamesPlayed: Int = 0,
        val history: List<GameRecord> = emptyList()
    )

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getGameStats(context: Context, gameId: String): GameStats {
        val prefs = getPrefs(context)
        val lastScore = prefs.getInt("${gameId}_last_score", 0)
        val highScore = prefs.getInt("${gameId}_high_score", 0)
        val jsonHistory = prefs.getString("${gameId}_history", "[]") ?: "[]"

        val historyList = mutableListOf<GameRecord>()
        try {
            val jsonArray = JSONArray(jsonHistory)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val score = obj.optInt("score", 0)
                val timestamp = obj.optLong("timestamp", 0L)
                historyList.add(GameRecord(gameId = gameId, score = score, timestamp = timestamp))
            }
        } catch (_: Exception) {}

        return GameStats(
            gameId = gameId,
            lastScore = lastScore,
            highScore = highScore,
            totalGamesPlayed = historyList.size,
            history = historyList
        )
    }

    fun recordScore(context: Context, gameId: String, score: Int): GameStats {
        if (score <= 0) return getGameStats(context, gameId)

        val currentStats = getGameStats(context, gameId)
        val newLastScore = score
        val newHighScore = maxOf(currentStats.highScore, score)

        val newRecord = GameRecord(gameId = gameId, score = score, timestamp = System.currentTimeMillis())
        val updatedHistory = listOf(newRecord) + currentStats.history
        val trimmedHistory = updatedHistory.take(50)

        val jsonArray = JSONArray()
        for (record in trimmedHistory) {
            val obj = JSONObject()
            obj.put("score", record.score)
            obj.put("timestamp", record.timestamp)
            jsonArray.put(obj)
        }

        getPrefs(context).edit()
            .putInt("${gameId}_last_score", newLastScore)
            .putInt("${gameId}_high_score", newHighScore)
            .putString("${gameId}_history", jsonArray.toString())
            .apply()

        return GameStats(
            gameId = gameId,
            lastScore = newLastScore,
            highScore = newHighScore,
            totalGamesPlayed = trimmedHistory.size,
            history = trimmedHistory
        )
    }

    fun getAllGameStats(context: Context): Map<String, GameStats> {
        return ALL_GAMES.associate { (id, _) ->
            id to getGameStats(context, id)
        }
    }

    fun clear(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    private const val KEY_IS_DARK_MODE = "is_dark_mode"

    fun isDarkMode(context: Context): Boolean? {
        val prefs = getPrefs(context)
        if (!prefs.contains(KEY_IS_DARK_MODE)) return null
        return prefs.getBoolean(KEY_IS_DARK_MODE, false)
    }

    fun setDarkMode(context: Context, isDark: Boolean?) {
        val prefs = getPrefs(context)
        if (isDark == null) {
            prefs.edit().remove(KEY_IS_DARK_MODE).apply()
        } else {
            prefs.edit().putBoolean(KEY_IS_DARK_MODE, isDark).apply()
        }
    }
}
