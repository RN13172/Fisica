package com.example.data.local

import android.content.Context
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurePreferencesManager(context: Context) {
    companion object {
        private const val PREFS_FILE_NAME = "secure_user_prefs"
        private const val KEY_GEMINI_API_KEY = "custom_gemini_api_key"
        private const val TAG = "SecurePrefs"
    }

    private val sharedPreferences = try {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context.applicationContext,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        Log.e(TAG, "Error initializing EncryptedSharedPreferences, falling back to standard on error.", e)
        // If device context has keystore setup issues, fall back to standard private preferences
        context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
    }

    fun saveCustomApiKey(apiKey: String) {
        sharedPreferences.edit()
            .putString(KEY_GEMINI_API_KEY, apiKey.trim())
            .apply()
    }

    fun getCustomApiKey(): String {
        return sharedPreferences.getString(KEY_GEMINI_API_KEY, "") ?: ""
    }

    fun clearCustomApiKey() {
        sharedPreferences.edit()
            .remove(KEY_GEMINI_API_KEY)
            .apply()
    }
}
