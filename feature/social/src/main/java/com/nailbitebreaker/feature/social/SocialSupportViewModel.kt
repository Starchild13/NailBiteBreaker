package com.nailbitebreaker.feature.social

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nailbitebreaker.core.data.HasAgentOrchestrator
import com.nailbitebreaker.core.model.SocialSupportState
import kotlinx.coroutines.flow.StateFlow

class SocialSupportViewModel(application: Application) : AndroidViewModel(application) {

    private val orchestrator = (application as HasAgentOrchestrator).orchestrator
    private val agent = orchestrator.socialSupportAgent

    val state: StateFlow<SocialSupportState> = agent.state

    fun sendMessage(text: String) {
        agent.sendMessage(text)
    }
}
