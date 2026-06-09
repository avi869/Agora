package com.example.agora.presentation.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.example.agora.R
import com.example.agora.constants.AppConstants
import com.example.agora.data.FirebaseRepository
import com.example.agora.data.LocalStorage
import com.example.agora.data.UserPreferenceManager
import com.example.agora.databinding.ActivityHomeBinding
import com.example.agora.model.CallRequest
import com.example.agora.model.CallStatus
import com.example.agora.model.CallType
import com.example.agora.presentation.PreJoinDialogFragment
import com.example.agora.presentation.viewModel.HomeViewModel
import com.example.agora.utils.PermissionHelper
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlin.jvm.java

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel = HomeViewModel()

    private val firebaseRepository = FirebaseRepository()

    private lateinit var prefManager: UserPreferenceManager

    private var myUserId = 0
    private var isCallNavigated = false
    companion object {
        const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onResume() {
        super.onResume()
        isCallNavigated = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefManager = UserPreferenceManager(this)
        myUserId = prefManager.getUserId()


        if (myUserId != 0) {
            binding.etMyId.setText(myUserId.toString())
        }

        firebaseRepository.observeCallRequest("room") { request ->
            if (request != null) {
                if (request.receiverId == myUserId && request.status == CallStatus.RINGING) {
                    if (!isCallNavigated) {
                        isCallNavigated = true
                        openIncomingCall(request)
                    }
                } else if (request.callerId == myUserId && request.status == CallStatus.ACCEPTED) {
                    if (!isCallNavigated) {
                        isCallNavigated = true
                        navigateToCall("room", request.callType)
                    }
                }
            }
        }

        setupListners()
        observeState()

        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->

                FirebaseDatabase.getInstance()
                    .getReference("users")
                    .child(myUserId.toString())
                    .child("fcmToken")
                    .setValue(token)

                Log.d("FCM_TOKEN", token)
            }

        val localStorage = LocalStorage(this)
        Log.d("LOCAL_USER_ID", "Saved User ID = ${localStorage.getUserId()}")
    }

    private fun openIncomingCall(request: CallRequest) {

        val intent = Intent(this, IncomingCallActivity::class.java)

        intent.putExtra("channel_id", request.channelId)
        intent.putExtra("call_type", request.callType)

        startActivity(intent)
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (PermissionHelper.hasPermissions(this)) {
                showPreJoinDialog()
            }
        }
    }

    private fun setupListners() {
        binding.etMyId.addTextChangedListener(
            afterTextChanged = {
                viewModel.onChannelIdChanged(it.toString())
            }
        )

        binding.btnJoin.setOnClickListener {
            val myId = binding.etMyId.text.toString().toIntOrNull() ?: 0
            prefManager.saveUserId(myId)

            if (PermissionHelper.hasPermissions(this)) {
                showPreJoinDialog()
            } else {
                PermissionHelper.requestPermissions(
                    this,
                    PERMISSION_REQUEST_CODE
                )
            }
        }
    }


    private fun showPreJoinDialog() {
        PreJoinDialogFragment { callType ->
            initiateCall(callType)
        }.show(supportFragmentManager, "pre_join")
    }

    private fun initiateCall(callType: CallType) {
        val myId = binding.etMyId.text.toString().toIntOrNull() ?: 0
        val receiverId = binding.etReceiverId.text.toString().toIntOrNull() ?: 0

        firebaseRepository.createCallRequest(
            CallRequest(
                callerId = myId,
                receiverId = receiverId,
                channelId = "room",
                callType = callType.name,
                status = CallStatus.RINGING,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    private fun navigateToCall(
        channelId: String,
        callType: String
    ) {
        Intent(this, CallActivity::class.java).apply {
            putExtra(AppConstants.CHANNEL_ID_KEY, channelId)
            putExtra(AppConstants.CALL_TYPE_KEY, callType)
            startActivity(this)
        }
    }

    private fun observeState() {

        lifecycleScope.launch {

            viewModel.isJoinEnabled.collect {

                binding.btnJoin.isEnabled = it
            }
        }
    }
}