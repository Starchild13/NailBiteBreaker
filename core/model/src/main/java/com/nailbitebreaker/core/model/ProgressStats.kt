package com.nailbitebreaker.core.model

/**
 * A snapshot of the user's habit-breaking progress.
 */
data class ProgressStats(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val todayCount: Int = 0,
    val totalUrges: Int = 0,
    val weeklyData: List<Int> = List(7) { 0 },
    val dailyStreaks: Map<Long, Int> = emptyMap()
)
