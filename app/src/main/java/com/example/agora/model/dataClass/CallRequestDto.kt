package com.example.agora.model.dataClass

data class CallRequestDto(
    val callerId: Int = 0,
    val receiverId: Int = 0,
    val channelId: String = "",
    val callType: String = "",
    val timestamp: Long = 0
)
