package com.nailbitebreaker.agents

import com.nailbitebreaker.core.data.RewardAgent
import com.nailbitebreaker.core.model.AgentEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RewardAgentTest {

    private lateinit var eventBus: MutableSharedFlow<AgentEvent>

    @Before
    fun setup() {
        eventBus = MutableSharedFlow(replay = 1)
    }

    private fun TestScope.createAgent() = RewardAgent(
        agentScope = this,
        eventBus = eventBus
    )

    @Test
    fun `initial state is not visible`() = runTest {
        val agent = createAgent()
        val state = agent.state.value
        assertFalse(state.isVisible)
        assertEquals(null, state.reward)
        assertEquals(0, state.totalSessions)
    }

    @Test
    fun `reacts to session completed with rotating reward`() = runTest {
        val agent = createAgent()
        agent.start()

        eventBus.emit(AgentEvent.SessionCompleted(totalSessions = 1))
        advanceUntilIdle()

        val state = agent.state.value
        assertTrue(state.isVisible)
        assertNotNull(state.reward)
        assertEquals(1, state.totalSessions)

        agent.stop()
    }

    @Test
    fun `reacts to session completed with milestone reward`() = runTest {
        val agent = createAgent()
        agent.start()

        eventBus.emit(AgentEvent.SessionCompleted(totalSessions = 5))
        advanceUntilIdle()

        val state = agent.state.value
        assertTrue(state.isVisible)
        assertNotNull(state.reward)
        assertEquals("5 Sessions!", state.reward?.milestone)
        assertEquals(5, state.totalSessions)

        agent.stop()
    }

    @Test
    fun `dismiss reward hides overlay`() = runTest {
        val agent = createAgent()
        agent.start()

        eventBus.emit(AgentEvent.SessionCompleted(totalSessions = 1))
        advanceUntilIdle()
        assertTrue(agent.state.value.isVisible)

        agent.dismissReward()
        assertFalse(agent.state.value.isVisible)

        agent.stop()
    }
}
