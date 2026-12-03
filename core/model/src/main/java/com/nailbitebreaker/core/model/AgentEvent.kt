package com.nailbitebreaker.core.model

/**
 * Sealed hierarchy of all events that can travel through the inter-agent event bus.
 */
sealed class AgentEvent {

    data class UrgeDetected(
        val trigger: String,
        val timestamp: Long = System.currentTimeMillis()
    ) : AgentEvent()

    data class CoachingUpdate(
        val technique: CoachingTechnique
    ) : AgentEvent()

    data class ProgressUpdate(
        val stats: ProgressStats
    ) : AgentEvent()

    data class SessionCompleted(
        val totalSessions: Int,
        val timestamp: Long = System.currentTimeMillis()
    ) : AgentEvent()
}
