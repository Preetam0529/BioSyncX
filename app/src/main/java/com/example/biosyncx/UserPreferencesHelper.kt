package com.example.biosyncx

import android.content.Context
import android.content.SharedPreferences

class UserPreferencesHelper(context: Context) {
    private val preferences: SharedPreferences = context.getSharedPreferences(
        "user_preferences", Context.MODE_PRIVATE
    )

    fun saveUsername(username: String) {
        preferences.edit().putString("username", username).apply()
    }

    fun getUsername(): String? {
        return preferences.getString("username", null)
    }

    fun clearUserData() {
        preferences.edit().clear().apply()
    }
}
