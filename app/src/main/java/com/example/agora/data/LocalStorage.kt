package com.example.agora.data

import android.content.Context

class LocalStorage(context: Context) {

    private val prefs = context.getSharedPreferences("agora_app", Context.MODE_PRIVATE)

    fun saveUserId(id: Int) {
        prefs.edit().putInt("user_id", id).apply()
    }

    fun getUserId(): Int {
        return prefs.getInt("user_id", 0)
    }
}