package com.nailbitebreaker.agents

import com.nailbitebreaker.core.data.DetectionAgent
import com.nailbitebreaker.core.model.AgentEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectionAgentTest {

    @Test
    fun `reportUrge emits urge detected event`() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val emittedEvents = mutableListOf<AgentEvent>()

        val agent = DetectionAgent(
            agentScope = scope,
            emit = { emittedEvents.add(it) }
        )

        agent.reportUrge("Boredom")

        assertEquals(1, emittedEvents.size)
        assertTrue(emittedEvents[0] is AgentEvent.UrgeDetected)
        assertEquals("Boredom", (emittedEvents[0] as AgentEvent.UrgeDetected).trigger)
    }
}
