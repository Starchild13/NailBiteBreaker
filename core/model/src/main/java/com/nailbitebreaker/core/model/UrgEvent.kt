package com.nailbitebreaker.core.model

/**
 * Domain model representing a single nail-biting urge event.
 *
 * Each row in the urge history corresponds to one time the user
 * tapped the urge button.
 */
data class UrgEvent(
    val id: Long = 0,
    val timestamp: Long,
    val trigger: String,
    val resolved: Boolean
)
