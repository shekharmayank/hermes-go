package com.mnksh.hermesgo.domain.repository

import com.mnksh.hermesgo.domain.model.ConnectionConfig
import com.mnksh.hermesgo.util.UiResult
import kotlinx.coroutines.flow.Flow

interface ConnectionRepository {

    fun observeConnections(): Flow<List<ConnectionConfig>>

    fun observeActiveConnection(): Flow<ConnectionConfig?>

    suspend fun getActiveConnection(): ConnectionConfig?

    suspend fun addConnection(config: ConnectionConfig): UiResult<Long>

    suspend fun switchConnection(id: Long): UiResult<Unit>

    suspend fun deleteConnection(id: Long): UiResult<Unit>

    suspend fun testConnection(config: ConnectionConfig): UiResult<Unit>
}
