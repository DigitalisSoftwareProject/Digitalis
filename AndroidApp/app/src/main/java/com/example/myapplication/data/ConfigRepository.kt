package com.example.myapplication.data

import android.content.Context
import android.content.SharedPreferences

class ConfigRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("config_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_BASE_URL = "base_url"
        private const val DEFAULT_BASE_URL = "http://134.245.1.240:1100" //Uni server
        //private const val DEFAULT_BASE_URL = "http://127.0.0.1:8080" //local Server
    }

    fun getBaseUrl(): String {
        return prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
    }

    fun updateBaseUrl(url: String) {
        if (url.isNotBlank()) {
            prefs.edit().putString(KEY_BASE_URL, url).apply()
        }
    }

    fun resetToDefault() {
        prefs.edit().putString(KEY_BASE_URL, DEFAULT_BASE_URL).apply()
    }
}

data class AppConfig(
    val baseUrl: String
)