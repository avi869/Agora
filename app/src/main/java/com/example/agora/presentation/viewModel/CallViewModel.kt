package com.example.agora.presentation.viewModel


import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.agora.constants.AppConstants
import com.example.agora.data.AgoraRepository
import io.agora.rtc2.IRtcEngineEventHandler

class CallViewModel : ViewModel() {

    private val repository = AgoraRepository()
    val callState = repository.callState
    private var isMuted = false

    fun joinChannel(channelId: String, isVideoCall: Boolean) {

        repository.joinChannel(channelId, isVideoCall)
    }

    fun initializeAgora(context: Context) {
        repository.initialize(
            context,
            AppConstants.AGORA_APP_ID,
        )
    }

    fun getEngine() = repository.getEngine()

    fun releaseAgora() {
        repository.destroy()
    }

    fun toggleMute() {
        isMuted = !isMuted
        repository.muteLocalAudio(isMuted)
    }

    fun isMuted(): Boolean {
        return isMuted
    }

    fun switchCamera() {
        repository.switchCamera()
    }
}