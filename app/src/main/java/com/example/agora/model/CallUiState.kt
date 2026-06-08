package com.example.agora.model

sealed class CallUiState {

    object Idle : CallUiState()
    object Connecting : CallUiState()
    object Connected : CallUiState()
    object Reconnecting : CallUiState()
    object Joined : CallUiState()

    data class RemoteUserJoined(
        val uid: Int
    ) : CallUiState()

    object RemoteUserLeft : CallUiState()

    data class Error(
        val message: String
    ) : CallUiState()
}