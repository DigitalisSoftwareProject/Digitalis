package com.example.myapplication.data

import android.content.Context
import android.util.Log
import com.example.myapplication.model.LoginRequest
import com.example.myapplication.model.RegistrationRequest
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.network.api.AuthService

class UserRepository(
    private val context: Context,
    private val tokenManager: TokenManager
) {
    suspend fun login(username: String, password: String): Boolean {
        return try {
            // Debug current URL before making request
            Log.d("UserRepository", "Current NetworkModule URL: ${NetworkModule.getCurrentBaseUrl()}")

            // Get a fresh AuthService every time
            val authService = NetworkModule.getFreshAuthService(context)

            Log.d("UserRepository", "Starting login for user: $username")
            // Make the login request
            val response = authService.login(LoginRequest(username, password))

            Log.d("UserRepository", "Login response: $response")
            Log.d("UserRepository", "Token: ${response.token}")
            Log.d("UserRepository", "Status: ${response.status}")

            // Save the token if it's successful
            if (response.token.isNotEmpty() && response.status == "success") {
                tokenManager.saveToken(response.token)
                tokenManager.saveUserInfo(response.username, response.userId)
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

    suspend fun register(username: String, password: String, firstname: String, lastname: String, address: String, birthdate: String): Boolean {
        return try {
            // Get a fresh AuthService every time
            val authService = NetworkModule.getFreshAuthService(context)
            // Make the register request
            val response = authService.register(RegistrationRequest(username, password, firstname, lastname, address, birthdate))

            // Save the Login-token if it's successful
            if(response.token.isNotEmpty() && response.status == "success") {
                tokenManager.saveToken(response.token)
                true
            } else {
                false
            }
        } catch (e: Exception) {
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

    fun getCurrentUsername(): String? {
        return tokenManager.getUsername()
    }
}