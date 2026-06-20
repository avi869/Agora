package com.example.agora.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.agora.constants.AppConstants
import com.example.agora.data.FirebaseRepository
import com.example.agora.model.CallStatus
import com.example.agora.model.RingingService
import com.example.agora.presentation.ui.CallActivity

class CallActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("CALL_ACTION", "action = ${intent.action}")
        Log.d("ACCEPT_RECEIVER", "onReceive triggered")

        val action = intent.action
        val channelId = intent.getStringExtra("channel_id") ?: return
        val callType = intent.getStringExtra("call_type") ?: return

        val firebaseRepository = FirebaseRepository()

        when (action) {

            "ACTION_ACCEPT_CALL" -> {

                Log.d("CALL_ACTION", "Updating status to ACCEPTED")
                Log.d("CALL_ACTION", "ACCEPT pressed")
                Log.d("CALL_ACTION", "channelId = $channelId")

                firebaseRepository.updateStatus(channelId, CallStatus.ACCEPTED)
                Log.d("CALL_ACTION", "Firebase update called")

                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(999)

                val callIntent = Intent(context, CallActivity::class.java).apply {

                        putExtra(AppConstants.CHANNEL_ID_KEY, channelId)
                        putExtra(AppConstants.CALL_TYPE_KEY, callType)

                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }

                context.startActivity(callIntent)
            }

            "ACTION_REJECT_CALL" -> {

                firebaseRepository.updateStatus(channelId,CallStatus.REJECTED)
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(999)
            }
        }
    }
}