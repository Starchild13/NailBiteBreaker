package com.nailbitebreaker.agents

import com.nailbitebreaker.core.data.SocialSupportAgent
import com.nailbitebreaker.core.model.AgentEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SocialSupportAgentTest {

    private lateinit var eventBus: MutableSharedFlow<AgentEvent>

    @Before
    fun setup() {
        eventBus = MutableSharedFlow(replay = 1)
    }

    private fun TestScope.createAgent() = SocialSupportAgent(
        agentScope = this,
        eventBus = eventBus
    )

    @Test
    fun `initial state has empty messages`() = runTest {
        val agent = createAgent()
        val state = agent.state.value
        assertTrue(state.messages.isEmpty())
        assertFalse(state.isTyping)
    }

    @Test
    fun `reacts to urge detected with greeting message`() = runTest {
        val agent = createAgent()
        agent.start()

        eventBus.emit(AgentEvent.UrgeDetected(trigger = "Work Stress"))
        advanceUntilIdle()

        val state = agent.state.value
        assertEquals(1, state.messages.size)
        assertTrue(state.messages[0].isFromAgent)
        assertTrue(state.messages[0].text.contains("Work Stress"))

        agent.stop()
    }

    @Test
    fun `sending message adds user message and agent response after delay`() = runTest {
        val agent = createAgent()
        agent.start()

        eventBus.emit(AgentEvent.UrgeDetected(trigger = "Anxiety"))
        advanceUntilIdle()

        agent.sendMessage("I feel stressed about work")

        var state = agent.state.value
        assertEquals(2, state.messages.size)
        assertFalse(state.messages[1].isFromAgent)
        assertEquals("I feel stressed about work", state.messages[1].text)
        assertTrue(state.isTyping)

        advanceUntilIdle()

        state = agent.state.value
        assertEquals(3, state.messages.size)
        assertTrue(state.messages[2].isFromAgent)
        assertTrue(state.messages[2].text.isNotBlank())
        assertFalse(state.isTyping)

        agent.stop()
    }
}
