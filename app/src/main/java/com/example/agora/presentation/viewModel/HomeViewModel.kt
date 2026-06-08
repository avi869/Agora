package com.example.agora.presentation.viewModel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel : ViewModel() {
    private val _channelId = MutableStateFlow("")

    private val _isJoinEnabled = MutableStateFlow(false)
    val isJoinEnabled: StateFlow<Boolean> = _isJoinEnabled.asStateFlow()

    fun onChannelIdChanged(channelId: String) {
        _channelId.value = channelId
        _isJoinEnabled.value = channelId.trim().isNotEmpty()
    }

    fun getChannelId(): String {
        return _channelId.value.trim()
    }
}