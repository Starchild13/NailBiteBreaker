package com.nailbitebreaker.core.data

import com.nailbitebreaker.core.model.Agent
import com.nailbitebreaker.core.model.AgentEvent
import kotlinx.coroutines.CoroutineScope

class DetectionAgent(
    @Suppress("unused") private val agentScope: CoroutineScope,
    private val emit: (AgentEvent) -> Unit
) : Agent {

    override val agentId: String = "detection-agent"

    override fun start() = Unit
    override fun stop() = Unit

    fun reportUrge(trigger: String) {
        val event = AgentEvent.UrgeDetected(trigger = trigger)
        emit(event)
    }
}
