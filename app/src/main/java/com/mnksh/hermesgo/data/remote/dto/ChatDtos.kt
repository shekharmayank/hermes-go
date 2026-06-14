package com.mnksh.hermesgo.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionRequest(
    val model: String = "hermes-agent",
    val messages: List<ChatMessageDto>,
    val stream: Boolean = true,
    @SerialName("session_id")
    val sessionId: String? = null
)

@Serializable
data class ChatMessageDto(
    val role: String,
    val content: String
)

@Serializable
data class ChatCompletionResponse(
    val id: String,
    val `object`: String,
    val created: Long,
    val model: String,
    val choices: List<Choice>,
    val usage: UsageDto? = null
)

@Serializable
data class Choice(
    val index: Int,
    val message: ChatMessageDto? = null,
    val delta: DeltaDto? = null,
    @SerialName("finish_reason")
    val finishReason: String? = null
)

@Serializable
data class DeltaDto(
    val role: String? = null,
    val content: String? = null
)

@Serializable
data class UsageDto(
    @SerialName("prompt_tokens")
    val promptTokens: Int = 0,
    @SerialName("completion_tokens")
    val completionTokens: Int = 0,
    @SerialName("total_tokens")
    val totalTokens: Int = 0
)

@Serializable
data class SseChunk(
    val choices: List<SseChoice>? = null,
    val usage: UsageDto? = null
)

@Serializable
data class SseChoice(
    val delta: DeltaDto = DeltaDto(),
    @SerialName("finish_reason")
    val finishReason: String? = null,
    val index: Int = 0
)
