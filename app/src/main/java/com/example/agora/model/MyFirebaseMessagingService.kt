package com.example.agora.model

import android.content.Intent
import android.util.Log
import com.example.agora.data.LocalStorage
import com.example.agora.presentation.ui.IncomingCallActivity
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

        val type = message.data["type"]

        if (type == "incoming_call") {
            val intent = Intent(this, IncomingCallActivity::class.java)

            intent.putExtra("channel_id", message.data["channelId"])
            intent.putExtra("call_type", message.data["callType"])
            intent.putExtra("caller_id", message.data["callerId"])
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            startActivity(intent)
        }
    }

    private fun saveToken(token: String) {

        val myUserId = LocalStorage(this).getUserId()

        Log.d("USER_ID", myUserId.toString())
        Log.d("USER_ID", LocalStorage(this).getUserId().toString())

        FirebaseDatabase.getInstance().getReference("users").child(myUserId.toString())
            .child("fcmToken")
            .setValue(token)
    }
}