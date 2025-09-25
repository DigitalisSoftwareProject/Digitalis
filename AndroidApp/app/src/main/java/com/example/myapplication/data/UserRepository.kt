package com.example.myapplication.data

import android.util.Log
import com.example.myapplication.model.LoginRequest
import com.example.myapplication.network.api.AuthService

class UserRepository(
    private val apiService: AuthService,
    private val tokenManager: TokenManager
) {
    suspend fun login(username: String, password: String): Boolean {
        return try {
            Log.d("UserRepository", "Starting login for user: $username")

            val response = apiService.login(LoginRequest(username, password))
            Log.d("UserRepository", "Login response: $response")
            Log.d("UserRepository", "Token: ${response.token}")
            Log.d("UserRepository", "Status: ${response.status}")

            if (response.token.isNotEmpty() && response.status == "success") {
                tokenManager.saveToken(response.token)
                Log.d("UserRepository", "Token saved successfully - login SUCCESS")
                true
            } else {
                Log.e("UserRepository", "Login failed - empty token or unsuccessful status")
                false
            }
        } catch (e: Exception) {
            Log.e("UserRepository", "Login error: ${e.message}", e)
            false
        }
    }

    fun logout() {
        tokenManager.clearTokens()
        Log.d("UserRepository", "User logged out")
    }

    fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }

    fun getToken(): String? {
        return tokenManager.getToken()
    }
}