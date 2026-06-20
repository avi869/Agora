package com.example.agora.data

import android.util.Log
import com.example.agora.model.CallRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class FirebaseRepository {
    private val database = FirebaseDatabase.getInstance()

    private val callRef =
        database.getReference("call_requests")

    fun createCallRequest(
        request: CallRequest
    ) {

        callRef
            .child(request.channelId)
            .setValue(request)
    }

    fun observeCallRequest(channelId: String, onResult: (CallRequest?) -> Unit
    ) {

        callRef.child(channelId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {

                    Log.d("FIREBASE_RAW", snapshot.value.toString())
                    Log.d("FIREBASE_TYPES", "callerId=${snapshot.child("callerId").value} " +
                                "receiverId=${snapshot.child("receiverId").value}"
                    )
                    Log.d("FIREBASE_TYPES", snapshot.child("callerId").value?.javaClass?.simpleName.toString())

                    try {
                        val request = snapshot.getValue(CallRequest::class.java)

                        Log.d("CALL_REQUEST", request.toString())
                        onResult(request)

                    } catch (e: Exception) {
                        Log.e("FIREBASE_ERROR", e.stackTraceToString())
                    }
                }
                override fun onCancelled(error: DatabaseError) {

                    Log.e("FIREBASE_ERROR", error.message)
                }
                }
            )
    }


    fun observeCallStatus(
        channelId: String,
        onStatusChanged: (String?) -> Unit
    ) {

        callRef.child(channelId).child("status")
            .addValueEventListener(
                object : ValueEventListener {

                    override fun onDataChange(snapshot: DataSnapshot) {

                        onStatusChanged(snapshot.getValue(String::class.java))
                    }

                    override fun onCancelled(error: DatabaseError) {

                    }
                }
            )
    }

    fun updateStatus(
        channelId: String,
        status: String
    ) {

        callRef.child(channelId)
            .child("status")
            .setValue(status)
    }

    fun removeCallRequest(channelId: String) {

        callRef.child(channelId)
            .removeValue()
    }
}