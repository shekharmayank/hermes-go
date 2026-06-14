package com.mnksh.hermesgo.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mnksh.hermesgo.domain.model.ChatStreamEvent
import com.mnksh.hermesgo.domain.model.Message
import com.mnksh.hermesgo.domain.model.MessageRole
import com.mnksh.hermesgo.domain.repository.ChatRepository
import com.mnksh.hermesgo.domain.repository.SessionRepository
import com.mnksh.hermesgo.service.ChatStreamService
import com.mnksh.hermesgo.service.ChatStreamState
import com.mnksh.hermesgo.util.UiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val isLoadingFromServer: Boolean = false,
    val isStreaming: Boolean = false,
    val isThinking: Boolean = false,
    val streamedContent: String = "",
    val activeToolName: String? = null,
    val toolStatus: String? = null,
    val statusMessage: String? = null,
    val toolCards: List<ToolCardState> = emptyList(),
    val error: String? = null,
    val canRetry: Boolean = false,
    val lastFailedInput: String? = null,
    val streamStartTimeMs: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = true
)

data class ToolCardState(
    val id: String,
    val name: String,
    val status: String,
    val isComplete: Boolean,
    val emoji: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    application: Application,
    private val sessionRepository: SessionRepository,
    private val chatRepository: ChatRepository,
    private val streamState: ChatStreamState
) : AndroidViewModel(application) {

    private val appContext: Application get() = getApplication()

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var currentSessionId: String? = null
    private var streamingJob: Job? = null
    private var elapsedJob: Job? = null
    private var observeJob: Job? = null
    private var lastUserMessage: Message? = null
    private var currentSessionMessageCount: Int = 0
    private var loadedMessageCount: Int = 0

    fun loadSession(sessionId: String) {
        android.util.Log.d("ChatVM", "loadSession: $sessionId")
        currentSessionId = sessionId
        observeJob?.cancel()
        _uiState.update { it.copy(isLoading = true, messages = emptyList(), isLoadingMore = false, canLoadMore = true) }
        observeJob = viewModelScope.launch {
            sessionRepository.observeMessages(sessionId).collect { messages ->
                android.util.Log.d("ChatVM", "observeMessages emitted ${messages.size} messages")
                _uiState.update {
                    it.copy(
                        messages = messages,
                        isLoading = messages.isEmpty() && it.isLoading
                    )
                }
            }
        }
        viewModelScope.launch {
            val sessionInfo = sessionRepository.getSessionInfo(sessionId)
            currentSessionMessageCount = sessionInfo.messageCount
            val initial = if (sessionInfo.messageCount <= 20) {
                sessionInfo.messageCount
            } else {
                20
            }
            loadedMessageCount = 0
            val offset = if (sessionInfo.messageCount <= 20) 0 else maxOf(0, currentSessionMessageCount - initial)
            android.util.Log.d("ChatVM", "loadSession: total=$currentSessionMessageCount, initial=$initial, offset=$offset")
            val result = sessionRepository.loadMessages(
                sessionId = sessionId,
                limit = initial,
                offset = offset
            )
            android.util.Log.d("ChatVM", "loadSession result: ${if (result is UiResult.Success) "${result.data.size} messages" else "error: ${(result as UiResult.Error).message}"}")
            if (result is UiResult.Success) {
                loadedMessageCount = result.data.size
            }
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    canLoadMore = loadedMessageCount < currentSessionMessageCount
                )
            }
        }
    }

    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun sendMessage(sessionId: String) {
        val input = _uiState.value.inputText.trim()
        if (input.isBlank() || _uiState.value.isStreaming) return
        startStream(sessionId, input)
    }

    fun retryLastMessage() {
        val lastInput = _uiState.value.lastFailedInput ?: return
        val sessionId = currentSessionId ?: return
        _uiState.update {
            it.copy(
                error = null,
                canRetry = false,
                lastFailedInput = null,
                messages = if (it.messages.lastOrNull()?.role == MessageRole.USER) {
                    it.messages.dropLast(1)
                } else {
                    it.messages
                }
            )
        }
        startStream(sessionId, lastInput, addUserMessage = true)
    }

    fun loadMoreMessages() {
        val sessionId = currentSessionId ?: return
        if (_uiState.value.isLoadingMore || !_uiState.value.canLoadMore) return

        _uiState.update { it.copy(isLoadingMore = true) }

        viewModelScope.launch {
            val nextOffset = maxOf(0, currentSessionMessageCount - loadedMessageCount - 20)
            val actualLimit = minOf(20, currentSessionMessageCount - nextOffset)
            if (actualLimit <= 0) {
                _uiState.update { it.copy(isLoadingMore = false, canLoadMore = false) }
                return@launch
            }
            android.util.Log.d("ChatVM", "loadMoreMessages: total=$currentSessionMessageCount, loaded=$loadedMessageCount, offset=$nextOffset, limit=$actualLimit")
            val result = sessionRepository.loadOlderMessages(
                sessionId = sessionId,
                limit = actualLimit,
                offset = nextOffset
            )
            if (result is UiResult.Success) {
                loadedMessageCount = minOf(currentSessionMessageCount, loadedMessageCount + result.data.size)
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        canLoadMore = loadedMessageCount < currentSessionMessageCount
                    )
                }
            } else {
                _uiState.update { it.copy(isLoadingMore = false) }
            }
        }
    }

    private fun startStream(
        sessionId: String,
        input: String,
        addUserMessage: Boolean = true
    ) {
        val now = System.currentTimeMillis()
        val userMessage = Message(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            role = MessageRole.USER,
            content = input,
            createdAt = now
        )
        lastUserMessage = userMessage

        val updatedMessages = if (addUserMessage) {
            _uiState.value.messages + userMessage
        } else {
            _uiState.value.messages
        }
        val chatMessages = updatedMessages.map {
            ChatRepository.ChatMessage(role = it.role.name.lowercase(), content = it.content)
        }

        _uiState.update {
            it.copy(
                messages = updatedMessages,
                inputText = "",
                isStreaming = true,
                isThinking = true,
                streamedContent = "",
                activeToolName = null,
                toolStatus = null,
                statusMessage = "Sending message...",
                toolCards = emptyList(),
                error = null,
                canRetry = false,
                lastFailedInput = null,
                streamStartTimeMs = now,
                elapsedSeconds = 0L
            )
        }

        viewModelScope.launch {
            sessionRepository.saveMessage(userMessage)
        }

        streamState.markStreaming(sessionId)
        ChatStreamService.start(appContext)

        elapsedJob?.cancel()
        elapsedJob = viewModelScope.launch {
            while (true) {
                delay(1_000)
                val start = _uiState.value.streamStartTimeMs
                if (start == 0L) break
                if (!_uiState.value.isStreaming) break
                val elapsed = (System.currentTimeMillis() - start) / 1000
                _uiState.update { it.copy(elapsedSeconds = elapsed) }
            }
        }

        streamingJob?.cancel()
        streamingJob = viewModelScope.launch {
            try {
                chatRepository.streamChat(
                    model = "hermes-agent",
                    messages = chatMessages,
                    sessionId = sessionId
                ).collect { event ->
                    handleStreamEvent(event, sessionId)
                }
            } catch (e: Exception) {
                elapsedJob?.cancel()
                streamState.markError(sessionId, e.message ?: "Stream failed")
                _uiState.update {
                    it.copy(
                        isStreaming = false,
                        isThinking = false,
                        statusMessage = null,
                        error = e.message ?: "Stream failed",
                        canRetry = true,
                        lastFailedInput = input
                    )
                }
            }
        }
    }

    private fun handleStreamEvent(event: ChatStreamEvent, sessionId: String) {
        when (event) {
            is ChatStreamEvent.Token -> {
                _uiState.update {
                    it.copy(
                        isThinking = false,
                        statusMessage = null,
                        streamedContent = it.streamedContent + event.content
                    )
                }
            }
            is ChatStreamEvent.ToolStart -> {
                val toolName = event.name.ifBlank { "tool" }
                val newCard = ToolCardState(
                    id = UUID.randomUUID().toString(),
                    name = toolName,
                    status = "starting...",
                    isComplete = false
                )
                _uiState.update {
                    it.copy(
                        isThinking = false,
                        statusMessage = null,
                        activeToolName = toolName,
                        toolStatus = "starting...",
                        toolCards = it.toolCards + newCard
                    )
                }
                streamState.updateToolName(sessionId, toolName)
            }
            is ChatStreamEvent.ToolProgress -> {
                val toolName = event.name.ifBlank { _uiState.value.activeToolName ?: "tool" }
                _uiState.update { current ->
                    val updatedCards = current.toolCards.toMutableList()
                    if (updatedCards.isNotEmpty()) {
                        val lastIdx = updatedCards.lastIndex
                        val last = updatedCards[lastIdx]
                        if (!last.isComplete) {
                            updatedCards[lastIdx] = last.copy(
                                name = toolName,
                                status = event.status.ifBlank { last.status },
                                isComplete = event.status.equals("completed", ignoreCase = true) ||
                                        event.status.equals("done", ignoreCase = true)
                            )
                        }
                    }
                    current.copy(
                        isThinking = false,
                        statusMessage = null,
                        activeToolName = if (event.status.equals("completed", ignoreCase = true)) null else toolName,
                        toolStatus = if (event.status.equals("completed", ignoreCase = true)) null else event.status.ifBlank { current.toolStatus },
                        toolCards = updatedCards
                    )
                }
            }
            is ChatStreamEvent.ToolComplete -> {
                _uiState.update { current ->
                    val updatedCards = current.toolCards.toMutableList()
                    if (updatedCards.isNotEmpty()) {
                        val lastIdx = updatedCards.lastIndex
                        updatedCards[lastIdx] = updatedCards[lastIdx].copy(isComplete = true, status = event.output.ifBlank { "done" })
                    }
                    current.copy(
                        activeToolName = null,
                        toolStatus = null,
                        toolCards = updatedCards
                    )
                }
            }
            is ChatStreamEvent.ToolError -> {
                _uiState.update { current ->
                    val updatedCards = current.toolCards.toMutableList()
                    if (updatedCards.isNotEmpty()) {
                        val lastIdx = updatedCards.lastIndex
                        updatedCards[lastIdx] = updatedCards[lastIdx].copy(isComplete = true, status = "error: ${event.message}")
                    }
                    current.copy(activeToolName = null, toolStatus = null, toolCards = updatedCards)
                }
            }
            is ChatStreamEvent.StatusUpdate -> {
                _uiState.update { it.copy(statusMessage = event.message) }
            }
            is ChatStreamEvent.MessageComplete -> {
                finalizeAssistantMessage(sessionId, isFinal = false)
            }
            is ChatStreamEvent.Done -> {
                if (_uiState.value.isStreaming) {
                    finalizeAssistantMessage(sessionId, isFinal = true)
                }
            }
            is ChatStreamEvent.Error -> {
                elapsedJob?.cancel()
                streamState.markError(sessionId, event.message)
                _uiState.update {
                    it.copy(
                        isStreaming = false,
                        isThinking = false,
                        activeToolName = null,
                        toolStatus = null,
                        statusMessage = null,
                        error = event.message,
                        canRetry = true,
                        lastFailedInput = _uiState.value.lastFailedInput
                            ?: lastUserMessage?.content
                    )
                }
            }
        }
    }

    private fun finalizeAssistantMessage(sessionId: String, isFinal: Boolean) {
        val currentState = _uiState.value
        val fullContent = currentState.streamedContent
        if (fullContent.isBlank() && currentState.toolCards.isEmpty() && !isFinal) return
        if (currentState.messages.lastOrNull()?.role == MessageRole.ASSISTANT
            && currentState.messages.lastOrNull()?.content == fullContent
            && currentState.toolCards.isEmpty()
        ) {
            _uiState.update {
                it.copy(
                    isStreaming = false,
                    isThinking = false,
                    streamedContent = "",
                    statusMessage = null,
                    activeToolName = null,
                    toolStatus = null
                )
            }
            elapsedJob?.cancel()
            streamState.markCompleted(sessionId)
            return
        }
        val toolCalls = if (currentState.toolCards.isNotEmpty()) {
            currentState.toolCards.map {
                com.mnksh.hermesgo.domain.model.ToolCall(
                    id = it.id,
                    name = it.name,
                    arguments = ""
                )
            }
        } else {
            null
        }
        val assistantMessage = Message(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            role = MessageRole.ASSISTANT,
            content = fullContent,
            toolCalls = toolCalls,
            createdAt = System.currentTimeMillis()
        )
        _uiState.update {
            it.copy(
                messages = it.messages + assistantMessage,
                isStreaming = false,
                isThinking = false,
                streamedContent = "",
                statusMessage = null,
                activeToolName = null,
                toolStatus = null,
                toolCards = emptyList()
            )
        }
        elapsedJob?.cancel()
        streamState.markCompleted(sessionId)
        viewModelScope.launch {
            sessionRepository.saveMessage(assistantMessage)
        }
    }

    fun stopStreaming() {
        val sessionId = currentSessionId
        streamingJob?.cancel()
        streamingJob = null
        elapsedJob?.cancel()
        streamState.markStopped(sessionId)
        ChatStreamService.stop(appContext)
        _uiState.update {
            it.copy(
                isStreaming = false,
                isThinking = false,
                activeToolName = null,
                toolStatus = null,
                statusMessage = "Stopped"
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null, canRetry = false) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        streamingJob?.cancel()
        elapsedJob?.cancel()
        observeJob?.cancel()
    }
}
