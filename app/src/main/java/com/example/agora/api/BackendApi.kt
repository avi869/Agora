package com.example.agora.api

import com.example.agora.model.dataClass.CallRequestDto
import com.example.agora.model.dataClass.CallResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface BackendApi {
    @POST("call")
    suspend fun sendCallRequest(@Body request: CallRequestDto): CallResponse
}