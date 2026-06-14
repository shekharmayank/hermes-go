package com.mnksh.hermesgo.data.remote.websocket

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.concurrent.atomic.AtomicLong

class JsonRpcClient(
    private val httpClient: HttpClient,
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    private val requestIdCounter = AtomicLong(1)
    private var session: WebSocketSession? = null
    private val _events = MutableSharedFlow<JsonRpcEvent>(extraBufferCapacity = 64)
    val events: Flow<JsonRpcEvent> = _events

    fun nextId(): Long = requestIdCounter.getAndIncrement()

    suspend fun connect(url: String) {
        httpClient.webSocket(url) {
            session = this
            coroutineScope {
                launch {
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            handleFrame(text)
                        }
                    }
                }
            }
        }
    }

    suspend fun sendRequest(method: String, params: JsonObject = buildJsonObject {}) {
        val request = buildJsonObject {
            put("jsonrpc", "2.0")
            put("id", nextId())
            put("method", method)
            put("params", params)
        }
        session?.send(Frame.Text(json.encodeToString(JsonElement.serializer(), request)))
    }

    suspend fun disconnect() {
        session?.close()
        session = null
    }

    private suspend fun handleFrame(text: String) {
        try {
            val element = json.decodeFromString<JsonElement>(text)
            val obj = element.jsonObject
            val id = obj["id"]?.jsonPrimitive?.content
            val method = obj["method"]?.jsonPrimitive?.content

            when {
                obj.containsKey("method") -> {
                    val params = obj["params"] as? JsonObject
                    _events.emit(
                        JsonRpcEvent.Notification(
                            method = method ?: "unknown",
                            params = params ?: buildJsonObject {}
                        )
                    )
                }
                obj.containsKey("result") -> {
                    _events.emit(
                        JsonRpcEvent.Response(
                            id = id ?: "",
                            result = obj["result"]
                        )
                    )
                }
                obj.containsKey("error") -> {
                    val error = obj["error"]?.jsonObject
                    _events.emit(
                        JsonRpcEvent.Error(
                            id = id ?: "",
                            code = error?.get("code")?.jsonPrimitive?.content?.toIntOrNull() ?: -1,
                            message = error?.get("message")?.jsonPrimitive?.content ?: "Unknown error"
                        )
                    )
                }
            }
        } catch (_: Exception) {
        }
    }
}

sealed interface JsonRpcEvent {
    data class Response(
        val id: String,
        val result: JsonElement?
    ) : JsonRpcEvent

    data class Notification(
        val method: String,
        val params: JsonObject
    ) : JsonRpcEvent

    data class Error(
        val id: String,
        val code: Int,
        val message: String
    ) : JsonRpcEvent
}
