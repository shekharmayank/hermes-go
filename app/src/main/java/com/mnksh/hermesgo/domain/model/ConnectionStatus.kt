package com.mnksh.hermesgo.domain.model

sealed interface ConnectionStatus {
    data object Unchecked : ConnectionStatus
    data object Connecting : ConnectionStatus
    data object Connected : ConnectionStatus
    data class Failed(val reason: String) : ConnectionStatus
}
