package com.nailbitebreaker.core.data

/**
 * Interface implemented by Application to provide access to [AgentOrchestrator]
 * without feature modules depending directly on the app module.
 */
interface HasAgentOrchestrator {
    val orchestrator: AgentOrchestrator
}
