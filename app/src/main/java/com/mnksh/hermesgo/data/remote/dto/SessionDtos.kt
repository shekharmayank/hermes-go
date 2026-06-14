package com.mnksh.hermesgo.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SessionListResponse(
    val sessions: List<SessionDto> = emptyList(),
    val total: Int = 0
)

@Serializable
data class SessionListDataResponse(
    val `object`: String? = null,
    val data: List<SessionDto> = emptyList(),
    val limit: Int = 50,
    val offset: Int = 0,
    @SerialName("has_more")
    val hasMore: Boolean = false
)

@Serializable
data class SessionDto(
    val id: String,
    val title: String? = null,
    val model: String? = null,
    val source: String? = null,
    @SerialName("user_id")
    val userId: String? = null,
    @SerialName("started_at")
    val startedAt: Double = 0.0,
    @SerialName("ended_at")
    val endedAt: Double? = null,
    @SerialName("last_active")
    val lastActive: Double? = null,
    @SerialName("end_reason")
    val endReason: String? = null,
    @SerialName("message_count")
    val messageCount: Int = 0,
    @SerialName("tool_call_count")
    val toolCallCount: Int = 0,
    @SerialName("input_tokens")
    val inputTokens: Int = 0,
    @SerialName("output_tokens")
    val outputTokens: Int = 0,
    @SerialName("cache_read_tokens")
    val cacheReadTokens: Int = 0,
    @SerialName("cache_write_tokens")
    val cacheWriteTokens: Int = 0,
    @SerialName("reasoning_tokens")
    val reasoningTokens: Int = 0,
    @SerialName("estimated_cost_usd")
    val estimatedCostUsd: Double = 0.0,
    @SerialName("actual_cost_usd")
    val actualCostUsd: Double? = null,
    @SerialName("api_call_count")
    val apiCallCount: Int = 0,
    @SerialName("parent_session_id")
    val parentSessionId: String? = null,
    val preview: String? = null,
    @SerialName("has_system_prompt")
    val hasSystemPrompt: Boolean = false,
    @SerialName("has_model_config")
    val hasModelConfig: Boolean = false,
    @SerialName("_lineage_root_id")
    val lineageRootId: String? = null
)

@Serializable
data class SessionMessagesResponse(
    val messages: List<MessageDto> = emptyList()
)

@Serializable
data class SessionMessagesDataResponse(
    val `object`: String? = null,
    @SerialName("session_id")
    val sessionId: String? = null,
    val data: List<MessageDto> = emptyList(),
    val messages: List<MessageDto> = emptyList()
)

@Serializable
data class MessageDto(
    val id: Long,
    @SerialName("session_id")
    val sessionId: String,
    val role: String,
    val content: String? = null,
    @SerialName("tool_calls")
    val toolCalls: List<ToolCallDto>? = null,
    @SerialName("tool_call_id")
    val toolCallId: String? = null,
    @SerialName("tool_name")
    val toolName: String? = null,
    val timestamp: Double = 0.0,
    @SerialName("token_count")
    val tokenCount: Int? = null,
    @SerialName("finish_reason")
    val finishReason: String? = null,
    val reasoning: String? = null,
    @SerialName("reasoning_content")
    val reasoningContent: String? = null,
    @SerialName("reasoning_details")
    val reasoningDetails: String? = null,
    @SerialName("codex_reasoning_items")
    val codexReasoningItems: String? = null,
    @SerialName("codex_message_items")
    val codexMessageItems: String? = null
)

@Serializable
data class ToolCallDto(
    val id: String,
    val type: String? = null,
    val function: ToolCallFunctionDto? = null
)

@Serializable
data class ToolCallFunctionDto(
    val name: String,
    val arguments: String
)

@Serializable
data class HealthResponse(
    val status: String,
    val platform: String? = null,
    val version: String? = null
)

@Serializable
data class HealthDetailedResponse(
    val status: String,
    val platform: String? = null,
    val version: String? = null,
    @SerialName("gateway_state")
    val gatewayState: String? = null,
    val platforms: Map<String, kotlinx.serialization.json.JsonElement>? = null,
    @SerialName("active_agents")
    val activeAgents: Int = 0,
    @SerialName("exit_reason")
    val exitReason: String? = null,
    @SerialName("updated_at")
    val updatedAt: Double? = null,
    val pid: Int? = null
)

@Serializable
data class ModelsResponse(
    val `object`: String = "list",
    val data: List<ModelDto> = emptyList()
)

@Serializable
data class ModelDto(
    val id: String,
    val `object`: String = "model",
    val created: Long = 0,
    @SerialName("owned_by")
    val ownedBy: String = "hermes",
    val permission: List<kotlinx.serialization.json.JsonElement> = emptyList(),
    val root: String? = null,
    val parent: String? = null
)

@Serializable
data class CapabilitiesResponse(
    val `object`: String = "hermes.api_server.capabilities",
    val platform: String? = null,
    val model: String? = null,
    val auth: CapabilitiesAuth? = null,
    val runtime: CapabilitiesRuntime? = null,
    val features: Map<String, kotlinx.serialization.json.JsonElement> = emptyMap(),
    val endpoints: Map<String, CapabilitiesEndpoint> = emptyMap()
)

@Serializable
data class CapabilitiesAuth(
    val type: String? = null,
    val required: Boolean = false
)

@Serializable
data class CapabilitiesRuntime(
    val mode: String? = null,
    val tool_execution: String? = null,
    val split_runtime: Boolean = false,
    val description: String? = null
)

@Serializable
data class CapabilitiesEndpoint(
    val method: String,
    val path: String
)

@Serializable
data class ToolsetsResponse(
    val `object`: String = "list",
    val data: List<ToolsetDto> = emptyList()
)

@Serializable
data class ToolsetDto(
    val name: String,
    val description: String = "",
    val enabled: Boolean = true,
    val tools: List<String> = emptyList()
)

@Serializable
data class CreateSessionRequest(
    val title: String? = null,
    val model: String? = null,
    val source: String = "api_server"
)

@Serializable
data class CreateSessionResponse(
    val `object`: String = "hermes.session",
    val session: SessionDto
)

@Serializable
data class UpdateSessionRequest(
    val title: String? = null
)

@Serializable
data class ForkSessionRequest(
    @SerialName("parent_session_id")
    val parentSessionId: String
)

@Serializable
data class RunResponse(
    @SerialName("run_id")
    val runId: String,
    val status: String,
    @SerialName("created_at")
    val createdAt: Double
)

@Serializable
data class RunStatusResponse(
    @SerialName("run_id")
    val runId: String,
    val status: String,
    @SerialName("created_at")
    val createdAt: Double? = null,
    @SerialName("started_at")
    val startedAt: Double? = null,
    @SerialName("finished_at")
    val finishedAt: Double? = null,
    @SerialName("session_id")
    val sessionId: String? = null,
    val error: String? = null
)
