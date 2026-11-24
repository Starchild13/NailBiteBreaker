package com.nailbitebreaker.core.model

enum class TechniqueType { BREATHING, GROUNDING, AFFIRMATION, DISTRACTION }

data class CoachingTechnique(
    val title: String,
    val description: String,
    val type: TechniqueType,
    val actionRoute: String? = null
)

data class CoachingState(
    val technique: CoachingTechnique? = null,
    val isActive: Boolean = false,
    val sessionCount: Int = 0
)
