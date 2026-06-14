package com.mnksh.hermesgo.data.repository

import com.mnksh.hermesgo.data.local.dao.MessageDao
import com.mnksh.hermesgo.data.local.dao.SessionDao
import com.mnksh.hermesgo.data.local.entity.MessageEntity
import com.mnksh.hermesgo.data.local.entity.SessionEntity
import com.mnksh.hermesgo.data.remote.HermesApiService
import com.mnksh.hermesgo.data.remote.dto.MessageDto
import com.mnksh.hermesgo.data.remote.dto.SessionDto
import com.mnksh.hermesgo.domain.model.Message
import com.mnksh.hermesgo.domain.model.MessageRole
import com.mnksh.hermesgo.domain.model.Session
import com.mnksh.hermesgo.domain.model.ToolCall
import com.mnksh.hermesgo.domain.repository.SessionRepository
import com.mnksh.hermesgo.util.UiResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao,
    private val messageDao: MessageDao,
    private val apiService: HermesApiService
) : SessionRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeSessions(): Flow<List<Session>> {
        return sessionDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeMessages(sessionId: String): Flow<List<Message>> {
        return messageDao.observeBySession(sessionId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeMessageCount(sessionId: String): Flow<Int> {
        return messageDao.observeBySession(sessionId).map { it.size }
    }

    override suspend fun refreshSessions(): UiResult<Unit> {
        return try {
            val result = apiService.listSessions()
            if (result.isSuccess) {
                val sessions = result.getOrThrow().map { it.toEntity() }
                sessionDao.upsertAll(sessions)
                UiResult.success(Unit)
            } else {
                UiResult.Error(result.exceptionOrNull()?.message ?: "Failed to fetch sessions")
            }
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Network error", e)
        }
    }

    override suspend fun loadMessages(
        sessionId: String,
        limit: Int,
        offset: Int
    ): UiResult<List<Message>> {
        return try {
            android.util.Log.d("HermesRepo", "loadMessages: fetching $sessionId (limit=$limit, offset=$offset)")
            val result = apiService.getSessionMessages(sessionId, limit = limit, offset = offset)
            if (result.isSuccess) {
                val dtos = result.getOrThrow()
                android.util.Log.d("HermesRepo", "loadMessages: got ${dtos.size} DTOs")
                val messages = dtos.map { it.toEntity(sessionId) }
                ensureSessionExists(sessionId)
                if (offset == 0) {
                    messageDao.deleteBySession(sessionId)
                }
                if (messages.isNotEmpty()) {
                    messageDao.upsertAll(messages)
                }
                val domainMessages = messages.map { it.toDomain() }
                UiResult.success(domainMessages)
            } else {
                UiResult.Error(result.exceptionOrNull()?.message ?: "Failed to fetch messages")
            }
        } catch (e: Exception) {
            android.util.Log.e("HermesRepo", "loadMessages: exception", e)
            UiResult.Error(e.message ?: "Network error", e)
        }
    }

    override suspend fun loadOlderMessages(
        sessionId: String,
        limit: Int,
        offset: Int
    ): UiResult<List<Message>> {
        return try {
            val result = apiService.getSessionMessages(sessionId, limit = limit, offset = offset)
            if (result.isSuccess) {
                val dtos = result.getOrThrow()
                val messages = dtos.map { it.toEntity(sessionId) }
                ensureSessionExists(sessionId)
                if (messages.isNotEmpty()) {
                    messageDao.upsertAll(messages)
                }
                UiResult.success(messages.map { it.toDomain() })
            } else {
                UiResult.Error(result.exceptionOrNull()?.message ?: "Failed to fetch messages")
            }
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Network error", e)
        }
    }

    override suspend fun deleteSession(id: String): UiResult<Unit> {
        return try {
            val serverResult = runCatching { apiService.deleteSession(id) }
            serverResult.onFailure {
                android.util.Log.w(
                    "HermesRepo",
                    "deleteSession: server delete failed (will still remove locally): ${it.message}"
                )
            }
            sessionDao.delete(id)
            UiResult.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("HermesRepo", "deleteSession: exception", e)
            UiResult.Error(e.message ?: "Delete failed", e)
        }
    }

    override suspend fun getSessionInfo(sessionId: String): Session {
        val local = sessionDao.getById(sessionId)?.toDomain()
        if (local != null) return local
        return Session(
            id = sessionId,
            title = null,
            model = null,
            source = null,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            endReason = null,
            messageCount = 0
        )
    }

    override suspend fun refreshSession(sessionId: String): UiResult<Session> {
        return try {
            val result = apiService.getSession(sessionId)
            if (result.isSuccess) {
                val sessionDto = result.getOrThrow()
                val entity = sessionDto.toEntity()
                sessionDao.upsert(entity)
                UiResult.success(entity.toDomain())
            } else {
                UiResult.Error(result.exceptionOrNull()?.message ?: "Failed to fetch session")
            }
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Network error", e)
        }
    }

    private suspend fun ensureSessionExists(sessionId: String) {
        if (sessionDao.getById(sessionId) == null) {
            sessionDao.upsert(
                SessionEntity(
                    id = sessionId,
                    title = null,
                    model = null,
                    source = null,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    endReason = null,
                    messageCount = 0
                )
            )
        }
    }

    override suspend fun saveMessage(message: Message): UiResult<Unit> {
        return try {
            ensureSessionExists(message.sessionId)
            messageDao.upsert(message.toEntity())
            val existing = sessionDao.getById(message.sessionId)
            if (existing != null) {
                val newCount = messageDao.getBySession(message.sessionId).size
                sessionDao.upsert(
                    existing.copy(
                        updatedAt = System.currentTimeMillis(),
                        messageCount = newCount
                    )
                )
            }
            UiResult.success(Unit)
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Failed to save message", e)
        }
    }

    override suspend fun saveMessages(messages: List<Message>): UiResult<Unit> {
        return try {
            messages.firstOrNull()?.let { ensureSessionExists(it.sessionId) }
            val entities = messages.map { it.toEntity() }
            messageDao.upsertAll(entities)
            messages.firstOrNull()?.let { first ->
                val existing = sessionDao.getById(first.sessionId)
                if (existing != null) {
                    val newCount = messageDao.getBySession(first.sessionId).size
                    sessionDao.upsert(
                        existing.copy(
                            updatedAt = System.currentTimeMillis(),
                            messageCount = newCount
                        )
                    )
                }
            }
            UiResult.success(Unit)
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Failed to save messages", e)
        }
    }

    override suspend fun searchMessages(query: String): UiResult<List<Message>> {
        return try {
            val entities = messageDao.search(query)
            UiResult.success(entities.map { it.toDomain() })
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Search failed", e)
        }
    }

    private fun SessionDto.toEntity() = SessionEntity(
        id = id,
        title = title,
        model = model,
        source = source,
        createdAt = (startedAt * 1000).toLong(),
        updatedAt = ((lastActive ?: endedAt ?: startedAt) * 1000).toLong(),
        endReason = endReason,
        messageCount = messageCount,
        preview = preview
    )

    private fun SessionEntity.toDomain() = Session(
        id = id,
        title = title,
        model = model,
        source = source,
        createdAt = createdAt,
        updatedAt = updatedAt,
        endReason = endReason,
        messageCount = messageCount,
        preview = preview
    )

    private fun MessageDto.toEntity(sessionId: String) = MessageEntity(
        id = id.toString(),
        sessionId = sessionId,
        role = role,
        content = content ?: "",
        toolCalls = toolCalls?.let { tcList ->
            json.encodeToString(
                tcList.map { tc ->
                    ToolCall(
                        id = tc.id,
                        name = tc.function?.name ?: "",
                        arguments = tc.function?.arguments ?: ""
                    )
                }
            )
        },
        toolCallId = toolCallId,
        toolName = toolName,
        reasoning = reasoning,
        finishReason = finishReason,
        createdAt = (timestamp * 1000).toLong()
    )

    private fun Message.toEntity() = MessageEntity(
        id = id,
        sessionId = sessionId,
        role = role.name.lowercase(),
        content = content,
        toolCalls = toolCalls?.let { json.encodeToString(it) },
        toolCallId = toolCallId,
        toolName = toolName,
        reasoning = reasoning,
        finishReason = finishReason,
        createdAt = createdAt
    )

    private fun MessageEntity.toDomain() = Message(
        id = id,
        sessionId = sessionId,
        role = MessageRole.fromString(role),
        content = content,
        toolCalls = toolCalls?.let {
            try {
                json.decodeFromString<List<ToolCall>>(it)
            } catch (_: Exception) { null }
        },
        toolCallId = toolCallId,
        toolName = toolName,
        reasoning = reasoning,
        finishReason = finishReason,
        createdAt = createdAt
    )
}
