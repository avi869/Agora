package com.example.agora.presentation.ui

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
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

        Log.d("INCOMING_CALL", "Activity Created")

        binding = ActivityIncomingCallBinding.inflate(layoutInflater)
        setContentView(binding.root)


        // Fix: Automatically clear status bar notification when the full-screen UI is active
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.cancel(999)


        startRingtone()

        val channelId = intent.getStringExtra("channel_id") ?: ""
        val callType = intent.getStringExtra("call_type") ?: "VIDEO"
        val finalChannelId = channelId.takeIf { it.isNotEmpty() } ?: "room"

        binding.tvChannelId.text = channelId
        binding.tvCallType.text = callType


             // Fix: Listen to database status changes and dismiss the activity if accepted/rejected/ended elsewhere
        firebaseRepository.observeCallStatus(finalChannelId) { status ->
            if (status == CallStatus.ACCEPTED || status == CallStatus.REJECTED || status == CallStatus.ENDED) {
                runOnUiThread {
                    stopRingtone()
                    finish()
                }
            }
        }



        binding.btnAccept.setOnClickListener {
            stopRingtone()
            firebaseRepository.updateStatus(finalChannelId, CallStatus.ACCEPTED)
            startActivity(
                Intent(this, CallActivity::class.java).apply {

                    putExtra(AppConstants.CHANNEL_ID_KEY, finalChannelId)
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
    override fun onStart() {
        super.onStart()

        Log.d("INCOMING_CALL", "onStart")
    }

    override fun onResume() {
        super.onResume()

        Log.d("INCOMING_CALL", "onResume")
    }
}