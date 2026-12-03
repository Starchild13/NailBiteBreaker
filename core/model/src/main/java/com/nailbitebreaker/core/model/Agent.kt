package com.nailbitebreaker.core.model

/**
 * Base contract that every agent in the multi-agent system must fulfill.
 */
interface Agent {
    val agentId: String
    fun start()
    fun stop()
}
