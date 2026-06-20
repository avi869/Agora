package com.example.agora.constants

import android.R
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build

class AgoraApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        createIncomingCallChannel()
    }

    private fun createIncomingCallChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                "incoming_call",
                "Incoming Calls",
                NotificationManager.IMPORTANCE_HIGH
            )

            channel.description = "Incoming Call Notifications"
            channel.enableVibration(true)

            channel.vibrationPattern = longArrayOf(0, 1000, 1000, 1000)

            val soundUri = Uri.parse("android.resource://${packageName}/${com.example.agora.R.raw.incoming_call}")

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .build()

            channel.setSound(
                soundUri,
                audioAttributes
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}