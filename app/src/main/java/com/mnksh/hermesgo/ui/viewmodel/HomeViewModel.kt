package com.mnksh.hermesgo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnksh.hermesgo.domain.model.ConnectionConfig
import com.mnksh.hermesgo.domain.model.Session
import com.mnksh.hermesgo.domain.repository.ConnectionRepository
import com.mnksh.hermesgo.domain.repository.SessionRepository
import com.mnksh.hermesgo.util.UiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class HomeUiState(
    val hasActiveConnection: Boolean = false,
    val activeConnection: ConnectionConfig? = null,
    val sessions: List<Session> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val connectionRepository: ConnectionRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            connectionRepository.observeActiveConnection().collect { active ->
                _uiState.value = _uiState.value.copy(
                    hasActiveConnection = active != null,
                    activeConnection = active
                )
            }
        }
        viewModelScope.launch {
            connectionRepository.observeConnections().collect { connections ->
                if (_uiState.value.activeConnection == null) {
                    val firstActive = connections.firstOrNull { it.isActive }
                    if (firstActive != null) {
                        _uiState.value = _uiState.value.copy(
                            hasActiveConnection = true,
                            activeConnection = firstActive
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            sessionRepository.observeSessions().collect { sessions ->
                _uiState.value = _uiState.value.copy(sessions = sessions)
            }
        }
    }

    fun refreshSessions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = sessionRepository.refreshSessions()
            when (result) {
                is UiResult.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
                is UiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }
    }

    fun createNewSessionId(): String = UUID.randomUUID().toString()

    fun deleteSession(id: String) {
        viewModelScope.launch {
            sessionRepository.deleteSession(id)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
