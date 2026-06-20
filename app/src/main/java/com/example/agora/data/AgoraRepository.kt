package com.example.agora.data

import android.content.Context
import android.util.Log
import com.example.agora.constants.AppConstants
import com.example.agora.model.CallUiState
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AgoraRepository {
    private var rtcEngine: RtcEngine? = null
    private val _callState = MutableStateFlow<CallUiState>(CallUiState.Idle)
    val callState: StateFlow<CallUiState> = _callState

    // Add this event handler inside the class:
    private val rtcEventHandler = object : IRtcEngineEventHandler() {

        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            Log.d("AgoraRepo", "Joined channel: $channel, uid: $uid")
            _callState.value = CallUiState.Joined
        }
        override fun onUserJoined(uid: Int, elapsed: Int) {
            Log.d("AgoraRepo", "Remote user joined: $uid")
            _callState.value = CallUiState.RemoteUserJoined(uid)
        }
        override fun onUserOffline(uid: Int, reason: Int) {
            Log.d("AgoraRepo", "Remote user offline: $uid")
            _callState.value = CallUiState.RemoteUserLeft
        }
//        override fun onError(err: Int) {
//            Log.e("AgoraRepo", "Error code: $err")
//            _callState.value = CallUiState.Error("Agora SDK Error: $err")
//        }
        override fun onError(err: Int) {
            // Log general SDK errors (e.g. -2 for invalid argument, or authentication errors)
            Log.e("AgoraRepo", "Agora SDK Error code: $err")
            _callState.value = CallUiState.Error("Agora SDK Error: $err")
        }
        override fun onTokenPrivilegeWillExpire(token: String?) {
            Log.w("AgoraRepo", "Token is about to expire soon!")
        }
        override fun onRequestToken() {
            Log.e("AgoraRepo", "Token has expired or is invalid!")
        }

        // connection state management
        override fun onConnectionStateChanged(state: Int, reason: Int) {

            when(state) {

                Constants.CONNECTION_STATE_CONNECTING ->
                    _callState.value = CallUiState.Connecting

                Constants.CONNECTION_STATE_CONNECTED ->
                    _callState.value = CallUiState.Connected

                Constants.CONNECTION_STATE_RECONNECTING ->
                    _callState.value = CallUiState.Reconnecting

                Constants.CONNECTION_STATE_FAILED ->
                    _callState.value = CallUiState.Error("Connection Failed")
            }
        }
    }

    fun initialize(context: Context, appId: String, ) {

        if (rtcEngine != null) return

        val config = RtcEngineConfig().apply {
            mContext = context
            mAppId = appId
            mEventHandler = rtcEventHandler
        }

        rtcEngine = RtcEngine.create(config)
        rtcEngine?.enableVideo()

        Log.d("AgoraRepo", "Agora Initialized")
    }

    fun muteLocalAudio(mute: Boolean) {
        rtcEngine?.muteLocalAudioStream(mute)
    }

    fun switchCamera() {
        rtcEngine?.switchCamera()
    }

    fun getEngine(): RtcEngine? {
        return rtcEngine
    }

    fun destroy() {

        rtcEngine?.leaveChannel()
        RtcEngine.destroy()
        rtcEngine = null
    }

    fun joinChannel(channelId: String, isVideoCall: Boolean) {

        Log.d("AgoraRepo", "Trying to join: $channelId")
        val options = ChannelMediaOptions()

        options.channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
        options.clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
        options.autoSubscribeAudio = true
        options.autoSubscribeVideo = true
        options.publishCameraTrack = isVideoCall
        options.publishMicrophoneTrack = true

       val result = rtcEngine?.joinChannel(AppConstants.AGORA_TOKEN, channelId, 0, options)
        Log.d("AgoraRepo", "joinChannel initiated for channel: '$channelId' (Result code: $result)")
        Log.d("AgoraRepo", "joinChannel result = $result")
        Log.d("AgoraRepo", "Channel: $channelId")
        Log.d("AgoraRepo", "Token: ${AppConstants.AGORA_TOKEN.take(15)}...")
    }
}
