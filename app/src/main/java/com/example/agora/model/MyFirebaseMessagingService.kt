package com.example.agora.model

import android.annotation.SuppressLint
import com.example.agora.R
import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.agora.data.LocalStorage
import com.example.agora.presentation.ui.CallActivity
import com.example.agora.presentation.ui.HomeActivity
import com.example.agora.presentation.ui.IncomingCallActivity
import com.example.agora.receiver.CallActionReceiver
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {

        super.onNewToken(token)
        Log.d("FCM_TOKEN", token)

        saveToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d("FCM", "Message Received")
        Log.d("FCM_DATA", message.data.toString())

        Log.d("FCM_NOTIFICATION", message.notification?.body ?: "No notification payload")

        val type = message.data["type"]

        // to check MyFirebaseMessagingService is actually entering your logic
        Log.d("FCM_TYPE", "type = $type")

        if (type == "incoming_call") {

            val callerId = message.data["callerId"] ?: ""
            val channelId = message.data["channelId"] ?: ""
            val callType = message.data["callType"] ?: "VIDEO"

            Log.d("FCM_CALL", "Creating intent")
            Log.d("FCM_CALL", "Starting activity")

          //  startActivity(intent)
            showIncomingCallNotification(callerId, channelId, callType)

            Log.d("FCM_CALL", "startActivity finished")
        }
    }

    private fun saveToken(token: String) {

        val myUserId = com.example.agora.data.UserPreferenceManager(this).getUserId()

        Log.d("USER_ID", myUserId.toString())
        Log.d("USER_ID", LocalStorage(this).getUserId().toString())

        FirebaseDatabase.getInstance().getReference("users").child(myUserId.toString())
            .child("fcmToken")
            .setValue(token)
    }
    @SuppressLint("MissingPermission")
    private fun showIncomingCallNotification(callerId: String, channelId: String, callType: String) {

        val acceptIntent = Intent(this, CallActivity::class.java).apply {

            putExtra(com.example.agora.constants.AppConstants.CHANNEL_ID_KEY, channelId)
            putExtra(com.example.agora.constants.AppConstants.CALL_TYPE_KEY, callType)
            putExtra("is_notification_accept", true) // Extra flag to mark call as accepted on start
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val acceptPendingIntent = PendingIntent.getActivity(this, 101, acceptIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)


        val rejectIntent = Intent(this, CallActionReceiver::class.java).apply {
            action = "ACTION_REJECT_CALL"
            putExtra("channel_id", channelId)
            putExtra("call_type", callType)
        }
        val rejectPendingIntent = PendingIntent.getBroadcast(this, 102, rejectIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)


        val notification = NotificationCompat.Builder(this, "incoming_call")
            .setSmallIcon(com.example.agora.R.mipmap.ic_launcher)
            .setContentTitle("Incoming Call")
            .setContentText("User $callerId is calling")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(android.R.drawable.ic_menu_call, "Accept", acceptPendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Reject", rejectPendingIntent)
            .build()

        NotificationManagerCompat.from(this).notify(999, notification)

        Log.d("NOTIFICATION", "Incoming call notification shown")
    }


}