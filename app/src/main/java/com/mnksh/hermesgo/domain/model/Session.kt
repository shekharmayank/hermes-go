package com.mnksh.hermesgo.domain.model

data class Session(
    val id: String,
    val title: String?,
    val model: String?,
    val source: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val endReason: String?,
    val messageCount: Int = 0,
    val toolCallCount: Int = 0,
    val isActive: Boolean = endReason == null,
    val preview: String? = null,
    val userId: String? = null,
    val inputTokens: Int = 0,
    val outputTokens: Int = 0,
    val cacheReadTokens: Int = 0,
    val cacheWriteTokens: Int = 0,
    val reasoningTokens: Int = 0,
    val estimatedCostUsd: Double = 0.0,
    val actualCostUsd: Double? = null,
    val apiCallCount: Int = 0,
    val parentSessionId: String? = null,
    val hasSystemPrompt: Boolean = false,
    val hasModelConfig: Boolean = false
)
