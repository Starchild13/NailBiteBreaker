package com.nailbitebreaker.core.data

import com.nailbitebreaker.core.model.Agent
import com.nailbitebreaker.core.model.AgentEvent
import com.nailbitebreaker.core.model.RewardInfo
import com.nailbitebreaker.core.model.RewardState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

class RewardAgent(
    private val agentScope: CoroutineScope,
    private val eventBus: SharedFlow<AgentEvent>
) : Agent {

    override val agentId: String = "reward-agent"

    private val rewards: List<RewardInfo> = listOf(
        RewardInfo("🌟", "Incredible! You resisted the urge — that's real strength!"),
        RewardInfo("💪", "Willpower champion! Your nails thank you."),
        RewardInfo("🎉", "Yes! Every resistance makes the next one even easier."),
        RewardInfo("🦁", "Fearless! Anxiety tried, but YOU won."),
        RewardInfo("🌈", "Beautiful self-control. Be proud of this moment!"),
        RewardInfo("🚀", "Habit broken, one session at a time. Keep soaring!"),
        RewardInfo("🧘", "Mind over habit. You're proving it works."),
        RewardInfo("✨", "That uncomfortable urge passed — it always does."),
        RewardInfo("🏅", "Session complete! You're building an amazing habit.")
    )

    private val milestones: Map<Int, RewardInfo> = mapOf(
        5  to RewardInfo("🎖️", "5 sessions completed! You're on a roll!", "5 Sessions!"),
        10 to RewardInfo("🔟", "10 coaching sessions! The habit is weakening.", "10 Sessions!"),
        25 to RewardInfo("🏆", "25 sessions! You are a habit-breaking machine.", "25 Sessions!"),
        50 to RewardInfo("👑", "50 sessions! You've truly transformed your habit.", "50 Sessions!")
    )

    private var rewardIndex = 0
    private var subscriptionJob: Job? = null

    private val _state = MutableStateFlow(RewardState())
    val state: StateFlow<RewardState> = _state.asStateFlow()

    override fun start() {
        subscriptionJob = agentScope.launch {
            eventBus
                .filterIsInstance<AgentEvent.SessionCompleted>()
                .collect { event -> onSessionCompleted(event) }
        }
    }

    override fun stop() {
        subscriptionJob?.cancel()
        subscriptionJob = null
    }

    private fun onSessionCompleted(event: AgentEvent.SessionCompleted) {
        val reward = milestones[event.totalSessions]
            ?: rewards[rewardIndex++ % rewards.size]

        _state.value = RewardState(
            isVisible = true,
            reward = reward,
            totalSessions = event.totalSessions
        )
    }

    fun dismissReward() {
        _state.value = _state.value.copy(isVisible = false)
    }
}
