package com.nailbitebreaker.core.model

data class ChatMessage(
    val text: String,
    val isFromAgent: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class SocialSupportState(
    val messages: List<ChatMessage> = emptyList(),
    val isTyping: Boolean = false
)
