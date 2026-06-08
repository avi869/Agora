//package com.example.agora.presentation.ui
//
//import android.content.Intent
//import android.os.Bundle
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import com.example.agora.R
//import com.example.agora.data.UserPreferenceManager
//import com.example.agora.databinding.ActivitySetupProfileBinding
//
//class SetupProfileActivity : AppCompatActivity() {
//
//    private lateinit var binding: ActivitySetupProfileBinding
//    private lateinit var pref: UserPreferenceManager
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        binding = ActivitySetupProfileBinding.inflate(layoutInflater)
//
//        pref = UserPreferenceManager(this)
//
//        binding.btnContinue.setOnClickListener {
//
//            val name = binding.etName.text
//                    .toString()
//                    .trim()
//
//            if(name.isNotEmpty()) {
//
//                pref.saveUserName(name)
//
//                startActivity(
//                    Intent(
//                        this,
//                        HomeActivity::class.java
//                    )
//                )
//
//                finish()
//            }
//        }
//    }
//}