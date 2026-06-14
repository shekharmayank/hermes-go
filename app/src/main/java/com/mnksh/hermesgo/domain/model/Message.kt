package com.mnksh.hermesgo.domain.model

import kotlinx.serialization.Serializable

data class Message(
    val id: String,
    val sessionId: String,
    val role: MessageRole,
    val content: String,
    val toolCalls: List<ToolCall>? = null,
    val toolCallId: String? = null,
    val toolName: String? = null,
    val reasoning: String? = null,
    val finishReason: String? = null,
    val createdAt: Long
)

enum class MessageRole {
    USER, ASSISTANT, TOOL, SYSTEM;

    companion object {
        fun fromString(raw: String): MessageRole = when (raw.lowercase()) {
            "user" -> USER
            "assistant" -> ASSISTANT
            "tool" -> TOOL
            "system" -> SYSTEM
            else -> USER
        }
    }
}

@Serializable
data class ToolCall(
    val id: String,
    val name: String,
    val arguments: String
)

data class ToolResult(
    val toolCallId: String,
    val output: String
)

data class UsageInfo(
    val promptTokens: Int,
    val completionTokens: Int,
    val totalTokens: Int
)
