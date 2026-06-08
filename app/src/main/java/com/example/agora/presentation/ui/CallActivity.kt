package com.example.agora.presentation.ui

import android.os.Bundle
import android.util.Log
import android.view.SurfaceView
import android.view.View
import androidx.activity.enableEdgeToEdge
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
    private val viewModel = CallViewModel()
    private var channelId = ""

    private val firebaseRepository = FirebaseRepository()

    private var callType = "VIDEO"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCallBinding.inflate(layoutInflater)
        setContentView(binding.root)


        channelId = intent.getStringExtra(AppConstants.CHANNEL_ID_KEY) ?: ""

        callType = intent.getStringExtra(AppConstants.CALL_TYPE_KEY) ?: "VIDEO"
        Log.d("CALL_TYPE", callType)

        initializeAgora()
        configureCallType()
        observeState()
        observeCallEnd()

        viewModel.joinChannel(channelId, callType == "VIDEO")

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

    private fun initializeAgora() {
        viewModel.initializeAgora(this)
    }

    private fun setupLocalVideo() {

        val surfaceView = SurfaceView(this)

        binding.localVideoContainer.addView(surfaceView)

        viewModel.getEngine()?.setupLocalVideo(
            VideoCanvas(
                surfaceView,
                VideoCanvas.RENDER_MODE_HIDDEN,
                0
            )
        )

        viewModel.getEngine()?.startPreview()
    }

    override fun onDestroy() {
        super.onDestroy()

        viewModel.releaseAgora()
    }

    private fun observeState() {

        lifecycleScope.launch {

            repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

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

    private fun setupRemoteVideo(
        uid: Int
    ) {

        if (callType == "AUDIO") {
            return
        }

        val surfaceView = SurfaceView(this)

        binding.remoteVideoContainer.removeAllViews()

        binding.remoteVideoContainer.addView(surfaceView)

        viewModel.getEngine()?.setupRemoteVideo(VideoCanvas(surfaceView,
                VideoCanvas.RENDER_MODE_HIDDEN,
                uid
            )
        )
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
}