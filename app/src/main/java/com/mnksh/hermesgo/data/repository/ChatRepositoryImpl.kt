package com.mnksh.hermesgo.data.repository

import com.mnksh.hermesgo.data.remote.HermesApiService
import com.mnksh.hermesgo.domain.model.ChatStreamEvent
import com.mnksh.hermesgo.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val apiService: HermesApiService
) : ChatRepository {

    override fun streamChat(
        model: String,
        messages: List<ChatRepository.ChatMessage>,
        sessionId: String?,
        sessionKey: String?,
        stream: Boolean
    ): Flow<ChatStreamEvent> {
        return apiService.streamChat(
            model = model,
            messages = messages.map { it.role to it.content },
            sessionId = sessionId,
            sessionKey = sessionKey
        )
    }
}
