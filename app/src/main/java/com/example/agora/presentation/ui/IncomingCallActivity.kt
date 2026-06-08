package com.example.agora.presentation.ui

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.agora.R
import com.example.agora.constants.AppConstants
import com.example.agora.data.FirebaseRepository
import com.example.agora.databinding.ActivityIncomingCallBinding
import com.example.agora.model.CallStatus

class IncomingCallActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null

    private lateinit var binding: ActivityIncomingCallBinding
    private val firebaseRepository = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityIncomingCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startRingtone()

        val channelId = intent.getStringExtra("channel_id") ?: ""
        val callType = intent.getStringExtra("call_type") ?: "VIDEO"

        binding.tvChannelId.text = channelId
        binding.tvCallType.text = callType


        binding.btnAccept.setOnClickListener {
            stopRingtone()
            firebaseRepository.updateStatus("room", CallStatus.ACCEPTED)
            startActivity(
                Intent(this, CallActivity::class.java).apply {

                    putExtra(AppConstants.CHANNEL_ID_KEY, "room")
                    putExtra(AppConstants.CALL_TYPE_KEY, callType)
                }
            )
            finish()
        }

        binding.btnReject.setOnClickListener {

            firebaseRepository.removeCallRequest("room")
            stopRingtone()
            finish()
        }
    }

    private fun startRingtone() {

        mediaPlayer = MediaPlayer.create(this, R.raw.incoming_call)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()
    }

    private fun stopRingtone() {

        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRingtone()
    }
}