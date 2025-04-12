package com.example.biosyncx

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

/**
 * Simple helper class to manage username storage and retrieval
 * with global static access
 */
class UsernameHelper private constructor(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    init {
        // Load username from SharedPreferences during initialization
        val storedUsername = sharedPreferences.getString(KEY_USERNAME, null)
        if (!storedUsername.isNullOrEmpty()) {
            currentUsername = storedUsername
            Log.d(TAG, "Username loaded: $currentUsername")
        }
    }

    /**
     * Get the stored username
     * @return The username or null if not available
     */
    fun getUsername(): String? {
        return currentUsername
    }

    /**
     * Save username to local storage
     * @param username The username to save
     */
    fun saveUsername(username: String) {
        // Update static variable
        currentUsername = username

        // Save to SharedPreferences
        sharedPreferences.edit()
            .putString(KEY_USERNAME, username)
            .apply()

        Log.d(TAG, "Username saved: $username")
    }

    /**
     * Clear the stored username (e.g., during logout)
     */
    fun clearUsername() {
        // Clear static variable
        currentUsername = null

        // Clear from SharedPreferences
        sharedPreferences.edit()
            .remove(KEY_USERNAME)
            .apply()

        Log.d(TAG, "Username cleared")
    }

    companion object {
        private const val PREF_NAME = "UserPrefs"
        private const val KEY_USERNAME = "username"
        private const val TAG = "UsernameHelper"

        // Global static variable to hold current username
        @JvmStatic
        var currentUsername: String? = null
            private set

        @Volatile
        private var INSTANCE: UsernameHelper? = null

        /**
         * Initialize the UsernameHelper in your Application class
         * @param context Application context
         */
        fun initialize(context: Context) {
            if (INSTANCE == null) {
                synchronized(this) {
                    if (INSTANCE == null) {
                        INSTANCE = UsernameHelper(context.applicationContext)
                    }
                }
            }
        }

        /**
         * Get the singleton instance
         * @param context Application context
         * @return The UsernameHelper instance
         */
        fun getInstance(context: Context): UsernameHelper {
            if (INSTANCE == null) {
                initialize(context)
            }
            return INSTANCE!!
        }
    }
}