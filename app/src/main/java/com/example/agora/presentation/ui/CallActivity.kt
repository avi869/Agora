package com.example.agora.presentation.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.SurfaceView
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.agora.R
import com.example.agora.constants.AppConstants
import com.example.agora.data.FirebaseRepository
import com.example.agora.databinding.ActivityCallBinding
import com.example.agora.model.CallStatus
import com.example.agora.model.CallUiState
import com.example.agora.presentation.viewModel.CallViewModel
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.video.VideoCanvas
import kotlinx.coroutines.launch

class CallActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCallBinding
    private val viewModel: CallViewModel by viewModels()
    private var channelId = ""
    private var callType = "VIDEO"
    private val firebaseRepository = FirebaseRepository()

    // Guard against joinChannel being called twice
    private var hasJoined = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCallBinding.inflate(layoutInflater)
        setContentView(binding.root)


        // Fix: Cancel the notification drawer notification if it is active
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.cancel(999)


        channelId = intent.getStringExtra(AppConstants.CHANNEL_ID_KEY) ?: ""
        callType = intent.getStringExtra(AppConstants.CALL_TYPE_KEY) ?: "VIDEO"

        // Fix: Fallback to "room" if channelId is empty
        val finalChannelId = channelId.takeIf { it.isNotEmpty() } ?: "room"

        Log.d("CALL_TYPE", callType)



                 // Fix: Update status to ACCEPTED in Firebase if launched from notification Accept button
        val isFromNotificationAccept = intent.getBooleanExtra("is_notification_accept", false)
        if (isFromNotificationAccept) {
            firebaseRepository.updateStatus(finalChannelId, CallStatus.ACCEPTED)
        }
        Log.d("CALL_TYPE", callType)


        viewModel.initializeAgora(this)
        configureCallType()
        observeState()
        observeCallEnd()

        if(!hasJoined) {
            hasJoined = true
            viewModel.joinChannel(channelId, callType == "VIDEO")
        }
        binding.btnEndCall.setOnClickListener {
            firebaseRepository.updateStatus(channelId, CallStatus.ENDED)
            firebaseRepository.removeCallRequest(channelId)
            viewModel.releaseAgora()
            finish()
        }


        binding.btnSwitchCamera.setOnClickListener {
            viewModel.switchCamera()
        }


        binding.btnMute.setOnClickListener {
            viewModel.toggleMute()
        }
    }


    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // If CallActivity already exists and FCM fires again, ignore it
        // Don't re-join the channel
        Log.d("CallActivity", "onNewIntent called — already in call, ignoring")
    }

    private fun configureCallType() {
        Log.d("CALL_TYPE", callType)
        when (callType) {
            "AUDIO" -> {
                Log.d("CALL_TYPE", "Audio Call")

                viewModel.getEngine()?.disableVideo()
                binding.localVideoContainer.visibility = View.GONE
                binding.remoteVideoContainer.visibility = View.GONE
            }
            "VIDEO" -> {
                Log.d("CALL_TYPE", "Video Call")

                viewModel.getEngine()?.enableVideo()
                binding.localVideoContainer.visibility = View.VISIBLE
                binding.remoteVideoContainer.visibility = View.VISIBLE
                setupLocalVideo()
            }
        }
    }


    private fun setupLocalVideo() {
        val surfaceView = SurfaceView(this)
        binding.localVideoContainer.addView(surfaceView)
        viewModel.getEngine()?.setupLocalVideo(
            VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, 0)
        )
        viewModel.getEngine()?.startPreview()
    }

    private fun setupRemoteVideo(uid: Int) {

        if (callType == "AUDIO") return
        val surfaceView = SurfaceView(this)
        binding.remoteVideoContainer.removeAllViews()
        binding.remoteVideoContainer.addView(surfaceView)
        viewModel.getEngine()?.setupRemoteVideo(VideoCanvas(surfaceView,VideoCanvas.RENDER_MODE_HIDDEN, uid)
        )
    }

    private fun observeState() {
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.callState.collect { state ->
                    when(state) {

                        // working only for Video Call
                        is CallUiState.Connecting -> {
                            binding.tvStatus.text =
                                "Connecting..."
                        }

                        is CallUiState.Connected -> {
                            binding.tvStatus.text =
                                "Connected"
                        }

                        is CallUiState.Reconnecting -> {
                            binding.tvStatus.text =
                                "Reconnecting..."
                        }

                        is CallUiState.Joined -> {
                            binding.tvStatus.text = "Joined"
                            Log.d("CALL", "Joined Channel")
                        }

                        is CallUiState.RemoteUserJoined -> {
                            Log.d("AGORA_REMOTE", "Setup remote video ${state.uid}")
                            binding.tvStatus.text = "Connected"
                            setupRemoteVideo(state.uid)
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    private fun observeCallEnd() {

        firebaseRepository.observeCallStatus(channelId) { status ->
            Log.d("CALL_END", "Status = $status")

            if (status == CallStatus.ENDED) {
                runOnUiThread {
                    viewModel.releaseAgora()
                    finish()
                }
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        viewModel.releaseAgora()
    }
}