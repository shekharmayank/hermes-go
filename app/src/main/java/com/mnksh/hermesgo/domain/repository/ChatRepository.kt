package com.mnksh.hermesgo.domain.repository

import com.mnksh.hermesgo.domain.model.ChatStreamEvent
import com.mnksh.hermesgo.util.UiResult
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    fun streamChat(
        model: String,
        messages: List<ChatMessage>,
        sessionId: String? = null,
        sessionKey: String? = null,
        stream: Boolean = true
    ): Flow<ChatStreamEvent>

    data class ChatMessage(
        val role: String,
        val content: String
    )
}
