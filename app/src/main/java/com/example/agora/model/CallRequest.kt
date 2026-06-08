package com.example.agora.model

data class CallRequest(
    val callerId: Int = 0,

    val receiverId: Int = 0,

    val channelId: String = "",

    val callType: String = "",

    val status: String = "ringing",

    val timestamp: Long = 0L
)
