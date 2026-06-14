package com.mnksh.hermesgo.data.repository

import com.mnksh.hermesgo.data.local.dao.ConnectionDao
import com.mnksh.hermesgo.data.local.entity.ConnectionEntity
import com.mnksh.hermesgo.data.remote.HermesApiService
import com.mnksh.hermesgo.domain.model.ConnectionConfig
import com.mnksh.hermesgo.domain.repository.ConnectionRepository
import com.mnksh.hermesgo.util.UiResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectionRepositoryImpl @Inject constructor(
    private val connectionDao: ConnectionDao,
    private val apiService: HermesApiService
) : ConnectionRepository {

    override fun observeConnections(): Flow<List<ConnectionConfig>> {
        return connectionDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeActiveConnection(): Flow<ConnectionConfig?> {
        return connectionDao.observeActive().map { it?.toDomain() }
    }

    override suspend fun getActiveConnection(): ConnectionConfig? {
        return connectionDao.getActive()?.toDomain()
    }

    override suspend fun addConnection(config: ConnectionConfig): UiResult<Long> {
        return try {
            val id = connectionDao.upsert(config.toEntity())
            UiResult.success(id)
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Failed to save connection", e)
        }
    }

    override suspend fun switchConnection(id: Long): UiResult<Unit> {
        return try {
            connectionDao.deactivateAll()
            connectionDao.activate(id)
            UiResult.success(Unit)
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Failed to switch connection", e)
        }
    }

    override suspend fun deleteConnection(id: Long): UiResult<Unit> {
        return try {
            connectionDao.delete(id)
            UiResult.success(Unit)
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Failed to delete connection", e)
        }
    }

    override suspend fun testConnection(config: ConnectionConfig): UiResult<Unit> {
        return try {
            // Temporarily switch context to test the connection
            val result = apiService.health()
            if (result.isSuccess) {
                UiResult.success(Unit)
            } else {
                UiResult.Error("Connection failed: ${result.exceptionOrNull()?.message}")
            }
        } catch (e: Exception) {
            UiResult.Error("Connection failed: ${e.message}", e)
        }
    }

    private fun ConnectionConfig.toEntity() = ConnectionEntity(
        id = id,
        label = label,
        host = host,
        gatewayPort = gatewayPort,
        dashboardPort = dashboardPort,
        useTls = useTls,
        apiKey = apiKey,
        isActive = isActive
    )

    private fun ConnectionEntity.toDomain() = ConnectionConfig(
        id = id,
        label = label,
        host = host,
        gatewayPort = gatewayPort,
        dashboardPort = dashboardPort,
        useTls = useTls,
        apiKey = apiKey,
        isActive = isActive
    )
}
