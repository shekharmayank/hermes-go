package com.mnksh.hermesgo.data.remote

import com.mnksh.hermesgo.data.remote.auth.authenticate
import com.mnksh.hermesgo.data.remote.dto.CapabilitiesResponse
import com.mnksh.hermesgo.data.remote.dto.ChatCompletionRequest
import com.mnksh.hermesgo.data.remote.dto.ChatMessageDto
import com.mnksh.hermesgo.data.remote.dto.CronJobDto
import com.mnksh.hermesgo.data.remote.dto.CreateSessionRequest
import com.mnksh.hermesgo.data.remote.dto.CreateSessionResponse
import com.mnksh.hermesgo.data.remote.dto.HealthDetailedResponse
import com.mnksh.hermesgo.data.remote.dto.HealthResponse
import com.mnksh.hermesgo.data.remote.dto.MemoryResponse
import com.mnksh.hermesgo.data.remote.dto.MessageDto
import com.mnksh.hermesgo.data.remote.dto.ModelsResponse
import com.mnksh.hermesgo.data.remote.dto.RunResponse
import com.mnksh.hermesgo.data.remote.dto.RunStatusResponse
import com.mnksh.hermesgo.data.remote.dto.SessionDto
import com.mnksh.hermesgo.data.remote.dto.SessionListDataResponse
import com.mnksh.hermesgo.data.remote.dto.SessionMessagesDataResponse
import com.mnksh.hermesgo.data.remote.dto.SessionMessagesResponse
import com.mnksh.hermesgo.data.remote.dto.SkillDto
import com.mnksh.hermesgo.data.remote.dto.SkillsListResponse
import com.mnksh.hermesgo.data.remote.dto.SseChunk
import com.mnksh.hermesgo.data.remote.dto.ToolsetsResponse
import com.mnksh.hermesgo.data.remote.dto.UpdateSessionRequest
import com.mnksh.hermesgo.data.remote.sse.sseFlow
import com.mnksh.hermesgo.domain.model.ChatStreamEvent
import com.mnksh.hermesgo.domain.model.UsageInfo
import com.mnksh.hermesgo.domain.repository.ConnectionRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Provider

class HermesApiService(
    private val httpClient: HttpClient,
    private val connectionRepositoryProvider: Provider<ConnectionRepository>,
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    private val connectionRepository: ConnectionRepository
        get() = connectionRepositoryProvider.get()

    private suspend fun gatewayUrl(path: String): String {
        val config = connectionRepository.getActiveConnection()
        return "${config?.gatewayBaseUrl ?: "http://127.0.0.1:8642"}$path"
    }

    private suspend fun dashboardUrl(path: String): String {
        val config = connectionRepository.getActiveConnection()
        return "${config?.dashboardBaseUrl ?: "http://127.0.0.1:9119"}$path"
    }

    // =================== Health ===================

    suspend fun health(): Result<HealthResponse> = runCatching {
        httpClient.get(gatewayUrl("/health")) {
            authenticate(connectionRepositoryProvider)
        }.body<HealthResponse>()
    }

    suspend fun healthDetailed(): Result<HealthDetailedResponse> = runCatching {
        httpClient.get(gatewayUrl("/health/detailed")) {
            authenticate(connectionRepositoryProvider)
        }.body<HealthDetailedResponse>()
    }

    // =================== Models ===================

    suspend fun models(): Result<ModelsResponse> = runCatching {
        httpClient.get(gatewayUrl("/v1/models")) {
            authenticate(connectionRepositoryProvider)
        }.body<ModelsResponse>()
    }

    // =================== Capabilities / Toolsets ===================

    suspend fun capabilities(): Result<CapabilitiesResponse> = runCatching {
        httpClient.get(gatewayUrl("/v1/capabilities")) {
            authenticate(connectionRepositoryProvider)
        }.body<CapabilitiesResponse>()
    }

    suspend fun toolsets(): Result<ToolsetsResponse> = runCatching {
        httpClient.get(gatewayUrl("/v1/toolsets")) {
            authenticate(connectionRepositoryProvider)
        }.body<ToolsetsResponse>()
    }

    // =================== Sessions ===================

    suspend fun listSessions(limit: Int = 50, offset: Int = 0): Result<List<SessionDto>> = runCatching {
        httpClient.get(gatewayUrl("/api/sessions?limit=$limit&offset=$offset")) {
            authenticate(connectionRepositoryProvider)
        }.body<SessionListDataResponse>().data
    }

    suspend fun getSession(sessionId: String): Result<SessionDto> = runCatching {
        httpClient.get(gatewayUrl("/api/sessions/$sessionId")) {
            authenticate(connectionRepositoryProvider)
        }.body<SessionDto>()
    }

    suspend fun createSession(request: CreateSessionRequest = CreateSessionRequest()): Result<SessionDto> = runCatching {
        httpClient.post(gatewayUrl("/api/sessions")) {
            authenticate(connectionRepositoryProvider)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<CreateSessionResponse>().session
    }

    suspend fun updateSession(sessionId: String, request: UpdateSessionRequest): Result<SessionDto> = runCatching {
        httpClient.patch(gatewayUrl("/api/sessions/$sessionId")) {
            authenticate(connectionRepositoryProvider)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<SessionDto>()
    }

    suspend fun deleteSession(sessionId: String): Result<Unit> = runCatching {
        val response = httpClient.delete(gatewayUrl("/api/sessions/$sessionId")) {
            authenticate(connectionRepositoryProvider)
        }
        if (response.status.value !in 200..299 && response.status.value != 404) {
            error("Delete failed: HTTP ${response.status.value}")
        }
    }

    suspend fun forkSession(sessionId: String): Result<SessionDto> = runCatching {
        httpClient.post(gatewayUrl("/api/sessions/$sessionId/fork")) {
            authenticate(connectionRepositoryProvider)
        }.body<SessionDto>()
    }

    // =================== Messages ===================

    suspend fun getSessionMessages(
        sessionId: String,
        limit: Int = 50,
        offset: Int = 0
    ): Result<List<MessageDto>> = runCatching {
        android.util.Log.d("HermesApi", "getSessionMessages: fetching $sessionId (limit=$limit, offset=$offset)")
        val response = httpClient.get(gatewayUrl("/api/sessions/$sessionId/messages?limit=$limit&offset=$offset")) {
            authenticate(connectionRepositoryProvider)
        }
        android.util.Log.d("HermesApi", "getSessionMessages: status=${response.status.value}")
        val rawText = response.bodyAsText()
        android.util.Log.d("HermesApi", "getSessionMessages: rawText length=${rawText.length}, first 200 chars=${rawText.take(200)}")

        // The Hermes server returns: {"object": "list", "session_id": "...", "data": [...]}
        val dataFormat = runCatching { json.decodeFromString<SessionMessagesDataResponse>(rawText) }
        dataFormat.getOrNull()?.let {
            android.util.Log.d("HermesApi", "getSessionMessages: dataFormat parsed, data.size=${it.data.size}, messages.size=${it.messages.size}")
            if (it.data.isNotEmpty()) return@runCatching it.data
            if (it.messages.isNotEmpty()) return@runCatching it.messages
        }
        if (dataFormat.isFailure) {
            android.util.Log.e("HermesApi", "getSessionMessages: dataFormat parse FAILED", dataFormat.exceptionOrNull())
        }
        val standard = runCatching { json.decodeFromString<SessionMessagesResponse>(rawText) }
        if (standard.getOrNull()?.messages?.isNotEmpty() == true) {
            return@runCatching standard.getOrNull()!!.messages
        }
        if (standard.isFailure) {
            android.util.Log.e("HermesApi", "getSessionMessages: standard parse FAILED", standard.exceptionOrNull())
        }
        val directList = runCatching { json.decodeFromString<List<MessageDto>>(rawText) }
        if (directList.getOrNull()?.isNotEmpty() == true) {
            return@runCatching directList.getOrNull()!!
        }
        if (directList.isFailure) {
            android.util.Log.e("HermesApi", "getSessionMessages: directList parse FAILED", directList.exceptionOrNull())
        }
        android.util.Log.w("HermesApi", "getSessionMessages: all parse attempts failed, returning empty list")
        emptyList()
    }

    // =================== Chat (Streaming) ===================

    fun streamChat(
        model: String,
        messages: List<Pair<String, String>>,
        sessionId: String? = null,
        sessionKey: String? = null
    ): Flow<ChatStreamEvent> = flow {
        emit(ChatStreamEvent.StatusUpdate("Connecting to agent..."))
        try {
            val request = ChatCompletionRequest(
                model = model,
                messages = messages.map { (role, content) -> ChatMessageDto(role, content) },
                stream = true,
                sessionId = sessionId
            )

            val response = httpClient.post(gatewayUrl("/v1/chat/completions")) {
                authenticate(connectionRepositoryProvider)
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Accept, "text/event-stream")
                header(HttpHeaders.CacheControl, "no-cache")
                header("X-Accel-Buffering", "no")
                if (sessionId != null) header("X-Hermes-Session-Id", sessionId)
                if (sessionKey != null) header("X-Hermes-Session-Key", sessionKey)
                setBody(request)
                timeout {
                    requestTimeoutMillis = Long.MAX_VALUE
                    socketTimeoutMillis = Long.MAX_VALUE
                    connectTimeoutMillis = 15_000
                }
            }

            if (response.status.value !in 200..299) {
                val errorText = try {
                    response.bodyAsChannel().readUTF8Line() ?: "HTTP ${response.status.value}"
                } catch (_: Exception) {
                    "HTTP ${response.status.value}"
                }
                emit(ChatStreamEvent.Error("Server returned ${response.status.value}: $errorText"))
                return@flow
            }

            emit(ChatStreamEvent.StatusUpdate("Connected. Waiting for agent..."))
            val channel = response.bodyAsChannel()
            var receivedAnyEvent = false

            channel.sseFlow().collect { sseEvent ->
                receivedAnyEvent = true
                handleSseEvent(sseEvent, json) { emit(it) }
            }

            if (!receivedAnyEvent) {
                emit(ChatStreamEvent.Error("No data received from server. The connection may have timed out."))
            } else {
                emit(ChatStreamEvent.Done)
            }
        } catch (e: java.net.SocketTimeoutException) {
            emit(ChatStreamEvent.Error("Connection timed out. The agent may still be working - try again."))
        } catch (e: java.net.ConnectException) {
            emit(ChatStreamEvent.Error("Could not connect to server. Check your connection."))
        } catch (e: java.net.UnknownHostException) {
            emit(ChatStreamEvent.Error("Unknown host. Check the server address."))
        } catch (e: Exception) {
            emit(ChatStreamEvent.Error(e.message ?: "Chat request failed"))
        }
    }

    // =================== SSE Parser ===================

    private suspend fun handleSseEvent(
        sseEvent: com.mnksh.hermesgo.data.remote.sse.SseEvent,
        json: Json,
        emit: suspend (ChatStreamEvent) -> Unit
    ) {
        val eventName = sseEvent.event
        val data = sseEvent.data
        if (data.isBlank()) return
        if (data == "[DONE]") {
            emit(ChatStreamEvent.Done)
            return
        }

        val rawJson = try {
            json.parseToJsonElement(data)
        } catch (_: Exception) {
            null
        }
        val obj = (rawJson as? JsonObject)

        // For NAMED events (hermes.*), use extractContent which knows how to find
        // content in custom shapes. For UNNAMED events (raw OpenAI-style chunks),
        // let the `else` branch parse the SseChunk and emit content from there.
        // This prevents the same content from being emitted twice.
        val hasNamedEvent = eventName != null

        if (hasNamedEvent) {
            val extractedContent = extractContent(obj)
            if (extractedContent != null) {
                val contentStr = extractedContent.toString()
                if (contentStr.isNotEmpty()) {
                    emit(ChatStreamEvent.Token(contentStr))
                }
            } else if (obj == null) {
                emit(ChatStreamEvent.Token(data))
            }
        }

        val extractedFinishReason = extractFinishReason(obj)
        if (extractedFinishReason != null) {
            emit(
                ChatStreamEvent.MessageComplete(
                    content = "",
                    finishReason = extractedFinishReason,
                    usage = null
                )
            )
        }

        when {
            eventName == "hermes.tool.start" -> {
                val name = extractToolName(obj) ?: "tool"
                val label = extractToolLabel(obj) ?: name
                emit(ChatStreamEvent.ToolStart(label, data))
            }
            eventName == "hermes.tool.progress" -> {
                val name = extractToolName(obj) ?: ""
                val label = extractToolLabel(obj) ?: name
                val status = extractStatus(obj) ?: data
                emit(ChatStreamEvent.ToolProgress(label, status))
            }
            eventName == "hermes.tool.complete" -> {
                val name = extractToolName(obj) ?: ""
                val label = extractToolLabel(obj) ?: name
                emit(ChatStreamEvent.ToolComplete(label, data))
            }
            eventName == "hermes.tool.error" -> {
                val name = extractToolName(obj) ?: ""
                val label = extractToolLabel(obj) ?: name
                val message = extractErrorMessage(obj) ?: data
                emit(ChatStreamEvent.ToolError(label, message))
            }
            eventName == "error" -> {
                val message = extractErrorMessage(obj) ?: data
                emit(ChatStreamEvent.Error(message))
            }
            eventName == "hermes.status" -> {
                val message = extractStatus(obj) ?: data
                emit(ChatStreamEvent.StatusUpdate(message))
            }
            eventName == "hermes.content" || eventName == "hermes.token" || eventName == "content" -> {
                // Content was already emitted by extractContent above
            }
            eventName != null && eventName.startsWith("hermes.") -> {
                emit(ChatStreamEvent.StatusUpdate(data))
            }
            else -> {
                // Unnamed (raw OpenAI-style chat.completion.chunk) event.
                // This is the SINGLE place that emits content for these chunks
                // (we skipped extractContent above for unnamed events).
                try {
                    val chunk = json.decodeFromString<SseChunk>(data)
                    val delta = chunk.choices?.firstOrNull()?.delta
                    val content = delta?.content
                    val finishReason = chunk.choices?.firstOrNull()?.finishReason

                    if (!content.isNullOrEmpty()) {
                        emit(ChatStreamEvent.Token(content))
                    }
                    if (finishReason != null) {
                        val usage = chunk.usage?.let {
                            UsageInfo(it.promptTokens, it.completionTokens, it.totalTokens)
                        }
                        emit(
                            ChatStreamEvent.MessageComplete(
                                content = "",
                                finishReason = finishReason,
                                usage = usage
                            )
                        )
                    }
                } catch (e: Exception) {
                    // Silently ignore malformed chunks
                }
            }
        }
    }

    private fun extractContent(obj: JsonObject?): Any? {
        if (obj == null) return null
        obj["choices"]?.let { choices ->
            if (choices is kotlinx.serialization.json.JsonArray) {
                choices.firstOrNull()?.let { choice ->
                    if (choice is JsonObject) {
                        choice["delta"]?.let { delta ->
                            if (delta is JsonObject) {
                                delta["content"]?.let { return it.jsonPrimitive.contentOrNull }
                            }
                        }
                        choice["message"]?.let { message ->
                            if (message is JsonObject) {
                                message["content"]?.let { return it.jsonPrimitive.contentOrNull }
                            }
                        }
                    }
                }
            }
        }
        obj["content"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["token"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["text"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["delta"]?.let { delta ->
            if (delta is JsonObject) {
                delta["content"]?.jsonPrimitive?.contentOrNull?.let { return it }
            }
        }
        return null
    }

    private fun extractFinishReason(obj: JsonObject?): String? {
        if (obj == null) return null
        obj["choices"]?.let { choices ->
            if (choices is kotlinx.serialization.json.JsonArray) {
                choices.firstOrNull()?.let { choice ->
                    if (choice is JsonObject) {
                        choice["finish_reason"]?.jsonPrimitive?.contentOrNull?.let { return it }
                    }
                }
            }
        }
        obj["finish_reason"]?.jsonPrimitive?.contentOrNull?.let { return it }
        return null
    }

    private fun extractToolName(obj: JsonObject?): String? {
        if (obj == null) return null
        obj["name"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["tool"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["tool_name"]?.jsonPrimitive?.contentOrNull?.let { return it }
        return null
    }

    private fun extractToolLabel(obj: JsonObject?): String? {
        if (obj == null) return null
        obj["label"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["emoji"]?.jsonPrimitive?.contentOrNull?.let { emoji ->
            val name = obj["tool"]?.jsonPrimitive?.contentOrNull
                ?: obj["name"]?.jsonPrimitive?.contentOrNull
            return if (name != null) "$emoji $name" else emoji
        }
        return null
    }

    private fun extractStatus(obj: JsonObject?): String? {
        if (obj == null) return null
        obj["status"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["message"]?.jsonPrimitive?.contentOrNull?.let { return it }
        return null
    }

    private fun extractToolCallId(obj: JsonObject?): String? {
        if (obj == null) return null
        obj["toolCallId"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["tool_call_id"]?.jsonPrimitive?.contentOrNull?.let { return it }
        return null
    }

    private fun extractErrorMessage(obj: JsonObject?): String? {
        if (obj == null) return null
        obj["error"]?.let { err ->
            if (err is JsonObject) {
                err["message"]?.jsonPrimitive?.contentOrNull?.let { return it }
            }
            err.jsonPrimitive.contentOrNull?.let { return it }
        }
        obj["message"]?.jsonPrimitive?.contentOrNull?.let { return it }
        return null
    }

    // =================== Runs (Stop / Status) ===================

    suspend fun stopRun(runId: String): Result<Unit> = runCatching {
        val response = httpClient.post(gatewayUrl("/v1/runs/$runId/stop")) {
            authenticate(connectionRepositoryProvider)
        }
        if (response.status.value !in 200..299) {
            error("Stop failed: HTTP ${response.status.value}")
        }
    }

    suspend fun getRunStatus(runId: String): Result<RunStatusResponse> = runCatching {
        httpClient.get(gatewayUrl("/v1/runs/$runId")) {
            authenticate(connectionRepositoryProvider)
        }.body<RunStatusResponse>()
    }

    // =================== Dashboard (best-effort, may 404) ===================

    suspend fun getMemory(): Result<MemoryResponse> = runCatching {
        httpClient.get(dashboardUrl("/api/memory")) {
            authenticate(connectionRepositoryProvider)
        }.body<MemoryResponse>()
    }

    suspend fun getCronJobs(): Result<List<CronJobDto>> = runCatching {
        val response = httpClient.get(dashboardUrl("/api/cron/jobs")) {
            authenticate(connectionRepositoryProvider)
        }
        val rawText = response.bodyAsText()
        val parsed = runCatching {
            json.decodeFromString<com.mnksh.hermesgo.data.remote.dto.CronJobListResponse>(rawText)
        }.getOrNull()
        parsed?.jobs?.takeIf { it.isNotEmpty() } ?: parsed?.data ?: emptyList()
    }

    suspend fun getSkills(): Result<List<SkillDto>> = runCatching {
        val response = httpClient.get(gatewayUrl("/v1/skills")) {
            authenticate(connectionRepositoryProvider)
        }
        val rawText = response.bodyAsText()
        val parsed = runCatching {
            json.decodeFromString<SkillsListResponse>(rawText)
        }.getOrNull()
        parsed?.data?.takeIf { it.isNotEmpty() } ?: parsed?.skills ?: emptyList()
    }
}
