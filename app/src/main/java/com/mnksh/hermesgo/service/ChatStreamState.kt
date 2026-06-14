package com.mnksh.hermesgo.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed class StreamStatus {
    data object Idle : StreamStatus()
    data class Streaming(val sessionId: String, val startedAtMs: Long, val toolName: String? = null) : StreamStatus()
    data class Completed(val sessionId: String, val completedAtMs: Long) : StreamStatus()
    data class Error(val sessionId: String, val message: String) : StreamStatus()
    data class Stopped(val sessionId: String) : StreamStatus()
}

@Singleton
class ChatStreamState @Inject constructor() {
    private val _status = MutableStateFlow<StreamStatus>(StreamStatus.Idle)
    val status: StateFlow<StreamStatus> = _status.asStateFlow()

    fun markStreaming(sessionId: String) {
        _status.value = StreamStatus.Streaming(sessionId, System.currentTimeMillis())
    }

    fun updateToolName(sessionId: String, toolName: String?) {
        val current = _status.value
        if (current is StreamStatus.Streaming && current.sessionId == sessionId) {
            _status.value = current.copy(toolName = toolName)
        }
    }

    fun markCompleted(sessionId: String) {
        _status.value = StreamStatus.Completed(sessionId, System.currentTimeMillis())
    }

    fun markError(sessionId: String, message: String) {
        _status.value = StreamStatus.Error(sessionId, message)
    }

    fun markStopped(sessionId: String?) {
        if (sessionId != null) {
            _status.value = StreamStatus.Stopped(sessionId)
        } else {
            _status.value = StreamStatus.Idle
        }
    }

    fun clear() {
        _status.value = StreamStatus.Idle
    }
}
