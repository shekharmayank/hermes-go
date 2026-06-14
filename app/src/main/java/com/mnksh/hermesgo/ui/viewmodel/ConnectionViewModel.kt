package com.mnksh.hermesgo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnksh.hermesgo.domain.model.ConnectionConfig
import com.mnksh.hermesgo.domain.model.ConnectionStatus
import com.mnksh.hermesgo.domain.repository.ConnectionRepository
import com.mnksh.hermesgo.util.UiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConnectionUiState(
    val connections: List<ConnectionConfig> = emptyList(),
    val activeConnection: ConnectionConfig? = null,
    val connectionStatuses: Map<Long, ConnectionStatus> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ConnectionViewModel @Inject constructor(
    private val connectionRepository: ConnectionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConnectionUiState())
    val uiState: StateFlow<ConnectionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            connectionRepository.observeConnections().collect { connections ->
                val statusMap = _uiState.value.connectionStatuses.toMutableMap()
                connections.forEach { conn ->
                    if (conn.id !in statusMap) {
                        statusMap[conn.id] = ConnectionStatus.Unchecked
                    }
                }
                _uiState.update {
                    it.copy(
                        connections = connections,
                        connectionStatuses = statusMap
                    )
                }
            }
        }
        viewModelScope.launch {
            connectionRepository.observeActiveConnection().collect { active ->
                _uiState.update { it.copy(activeConnection = active) }
            }
        }
    }

    fun addConnection(
        label: String,
        host: String,
        gatewayPort: Int,
        dashboardPort: Int,
        useTls: Boolean,
        apiKey: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val config = ConnectionConfig(
                label = label,
                host = host,
                gatewayPort = gatewayPort,
                dashboardPort = dashboardPort,
                useTls = useTls,
                apiKey = apiKey
            )
            val result = connectionRepository.addConnection(config)
            when (result) {
                is UiResult.Success -> {
                    val id = result.data
                    switchConnection(id)
                }
                is UiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun updateConnection(config: ConnectionConfig) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = connectionRepository.addConnection(config)
            when (result) {
                is UiResult.Success -> {
                    val id = result.data
                    _uiState.update { state ->
                        val newStatuses = state.connectionStatuses.toMutableMap()
                        newStatuses[id] = ConnectionStatus.Connecting
                        state.copy(
                            isLoading = false,
                            connectionStatuses = newStatuses
                        )
                    }
                    testConnection(id)
                }
                is UiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun switchConnection(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val switchResult = connectionRepository.switchConnection(id)
            when (switchResult) {
                is UiResult.Success -> {
                    _uiState.update { state ->
                        val newStatuses = state.connectionStatuses.toMutableMap()
                        newStatuses[id] = ConnectionStatus.Connecting
                        state.copy(connectionStatuses = newStatuses)
                    }
                    testConnection(id)
                }
                is UiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = switchResult.message)
                    }
                }
            }
        }
    }

    fun testConnection(id: Long) {
        viewModelScope.launch {
            val config = _uiState.value.connections.firstOrNull { it.id == id }
            if (config == null) {
                _uiState.update { state ->
                    val newStatuses = state.connectionStatuses.toMutableMap()
                    newStatuses[id] = ConnectionStatus.Failed("Connection not found")
                    state.copy(connectionStatuses = newStatuses)
                }
                return@launch
            }
            _uiState.update { state ->
                val newStatuses = state.connectionStatuses.toMutableMap()
                newStatuses[id] = ConnectionStatus.Connecting
                state.copy(connectionStatuses = newStatuses)
            }
            val result = connectionRepository.testConnection(config)
            _uiState.update { state ->
                val newStatuses = state.connectionStatuses.toMutableMap()
                newStatuses[id] = when (result) {
                    is UiResult.Success -> ConnectionStatus.Connected
                    is UiResult.Error -> ConnectionStatus.Failed(result.message)
                }
                state.copy(
                    isLoading = false,
                    connectionStatuses = newStatuses
                )
            }
        }
    }

    fun testAllConnections() {
        viewModelScope.launch {
            _uiState.value.connections.forEach { conn ->
                testConnection(conn.id)
            }
        }
    }

    fun deleteConnection(id: Long) {
        viewModelScope.launch {
            val result = connectionRepository.deleteConnection(id)
            if (result is UiResult.Error) {
                _uiState.update { it.copy(error = result.message) }
            } else {
                _uiState.update { state ->
                    val newStatuses = state.connectionStatuses.toMutableMap()
                    newStatuses.remove(id)
                    state.copy(connectionStatuses = newStatuses)
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
