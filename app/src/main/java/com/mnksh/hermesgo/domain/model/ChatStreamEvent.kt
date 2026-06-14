package com.mnksh.hermesgo.domain.model

sealed interface ChatStreamEvent {
    data class Token(val content: String) : ChatStreamEvent
    data class ToolStart(val name: String, val arguments: String) : ChatStreamEvent
    data class ToolProgress(val name: String, val status: String) : ChatStreamEvent
    data class ToolComplete(val name: String, val output: String) : ChatStreamEvent
    data class ToolError(val name: String, val message: String) : ChatStreamEvent
    data class StatusUpdate(val message: String) : ChatStreamEvent
    data class MessageComplete(
        val content: String,
        val finishReason: String?,
        val usage: UsageInfo? = null
    ) : ChatStreamEvent

    data object Done : ChatStreamEvent
    data class Error(val message: String) : ChatStreamEvent
}
