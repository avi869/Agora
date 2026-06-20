package com.example.agora.model

import android.app.Service.START_NOT_STICKY
import android.app.Service.STOP_FOREGROUND_REMOVE
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.os.Handler
import androidx.core.app.NotificationCompat
import com.example.agora.R
import com.example.agora.data.FirebaseRepository
import android.app.Service


class RingingService : Service() {

    companion object {
        const val ACTION_START  = "ACTION_START_RINGING"
        const val ACTION_STOP   = "ACTION_STOP_RINGING"
        const val EXTRA_CHANNEL = "channel_id"
        const val EXTRA_TYPE    = "call_type"
        private const val TIMEOUT_MS = 30_000L
    }

    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())

    // Auto-stop after 30 seconds → update Firebase to ENDED
    private val timeoutRunnable = Runnable {
        val channelId = currentChannelId ?: return@Runnable
        FirebaseRepository().updateStatus(channelId, CallStatus.ENDED)
        FirebaseRepository().removeCallRequest(channelId)
        stopSelf()
    }

    private var currentChannelId: String? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        when (intent?.action) {

            ACTION_START -> {
                currentChannelId = intent.getStringExtra(EXTRA_CHANNEL)
                startForegroundWithNotification()
                startRingtone()
                // Schedule auto-end after 30 seconds
                handler.postDelayed(timeoutRunnable, TIMEOUT_MS)
            }

            ACTION_STOP -> {
                handler.removeCallbacks(timeoutRunnable)
                stopSelf()
            }
        }

        return START_NOT_STICKY
        // WHY START_NOT_STICKY?
        // If Android kills this service, don't restart it automatically.
        // The call would be stale by then — no point ringing for a dead call.
    }

    private fun startForegroundWithNotification() {
        // ForegroundService requires a visible notification — this is mandatory
        // We reuse the incoming call notification the user already sees
        val notification = NotificationCompat.Builder(this, "incoming_call")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Incoming Call")
            .setContentText("Ringing...")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSilent(true) // silent — actual sound comes from MediaPlayer below
            .build()

        startForeground(998, notification)
    }

    private fun startRingtone() {
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.incoming_call)
            mediaPlayer?.isLooping = true
            mediaPlayer?.start()
        } catch (e: Exception) {
            Log.e("RingingService", "Failed to start ringtone: ${e.message}")
        }
    }

    private fun stopRingtone() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timeoutRunnable)
        stopRingtone()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}