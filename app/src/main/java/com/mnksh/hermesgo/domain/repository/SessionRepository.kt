package com.mnksh.hermesgo.domain.repository

import com.mnksh.hermesgo.domain.model.Message
import com.mnksh.hermesgo.domain.model.Session
import com.mnksh.hermesgo.util.UiResult
import kotlinx.coroutines.flow.Flow

interface SessionRepository {

    fun observeSessions(): Flow<List<Session>>

    fun observeMessages(sessionId: String): Flow<List<Message>>

    fun observeMessageCount(sessionId: String): Flow<Int>

    suspend fun refreshSessions(): UiResult<Unit>

    /**
     * Load messages from the server with pagination. Server is treated as the
     * source of truth: local messages for this session are deleted and replaced
     * with the server's response. Use this on initial open of a session so
     * nothing is missed even if the previous background stream was interrupted.
     */
    suspend fun loadMessages(
        sessionId: String,
        limit: Int = 20,
        offset: Int = 0
    ): UiResult<List<Message>>

    /**
     * Load older messages and add them to the local Room cache. Use this on
     * scroll-up to load the next page of history.
     */
    suspend fun loadOlderMessages(
        sessionId: String,
        limit: Int = 20,
        offset: Int = 0
    ): UiResult<List<Message>>

    suspend fun saveMessage(message: Message): UiResult<Unit>

    suspend fun saveMessages(messages: List<Message>): UiResult<Unit>

    suspend fun searchMessages(query: String): UiResult<List<Message>>

    suspend fun deleteSession(id: String): UiResult<Unit>

    /**
     * Fetch the latest session info from the server (or local cache as a fallback).
     * Used to determine the total message count for pagination.
     */
    suspend fun getSessionInfo(sessionId: String): Session

    suspend fun refreshSession(sessionId: String): UiResult<Session>
}
