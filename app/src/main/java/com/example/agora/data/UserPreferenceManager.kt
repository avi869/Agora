package com.example.agora.data

import android.content.Context

class UserPreferenceManager(
    private val context: Context
) {

    private val prefs = context.getSharedPreferences("user_pref", Context.MODE_PRIVATE)

    fun saveUserId(id: Int) {
        prefs.edit().putInt("user_id", id).apply()
    }
    fun getUserId(): Int {

        return prefs.getInt("user_id", 0)
    }
}