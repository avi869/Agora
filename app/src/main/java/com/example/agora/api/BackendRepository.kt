package com.example.agora.api

import com.example.agora.model.dataClass.CallRequestDto
import com.example.agora.model.dataClass.CallResponse

class BackendRepository {
    suspend fun sendCall(
        callerId: Int,
        receiverId: Int,
        channelId: String,
        callType: String
    ): CallResponse {

        return RetrofitClient.api.sendCallRequest(
            CallRequestDto(
                callerId,
                receiverId,
                channelId,
                callType
            )
        )
    }
}