package com.mnksh.hermesgo.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.mnksh.hermesgo.domain.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showToolCalls: Boolean = true,
    val streamResponses: Boolean = true,
    val connectionTimeoutSeconds: Int = 300,
    val appVersion: String = "1.0.0"
)

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setShowToolCalls(enabled: Boolean) {
        _uiState.update { it.copy(showToolCalls = enabled) }
    }

    fun setStreamResponses(enabled: Boolean) {
        _uiState.update { it.copy(streamResponses = enabled) }
    }

    fun setConnectionTimeout(seconds: Int) {
        _uiState.update { it.copy(connectionTimeoutSeconds = seconds) }
    }
}
