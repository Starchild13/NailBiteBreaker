package com.nailbitebreaker.feature.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nailbitebreaker.core.data.AgentOrchestrator
import com.nailbitebreaker.core.data.HasAgentOrchestrator
import com.nailbitebreaker.core.model.ProgressStats
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val orchestrator: AgentOrchestrator =
        (application as HasAgentOrchestrator).orchestrator

    val stats: StateFlow<ProgressStats> = orchestrator.progressAgent.stats

    fun reportUrge(trigger: String) {
        orchestrator.detectionAgent.reportUrge(trigger)
    }
}
