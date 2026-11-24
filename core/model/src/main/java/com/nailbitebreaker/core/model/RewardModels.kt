package com.nailbitebreaker.core.model

data class RewardInfo(
    val badge: String,
    val message: String,
    val milestone: String? = null
)

data class RewardState(
    val isVisible: Boolean = false,
    val reward: RewardInfo? = null,
    val totalSessions: Int = 0
)
