package com.example.myapplication.data

import com.example.myapplication.model.LoginRequest
import com.example.myapplication.network.api.AuthService

class UserRepository(
    private val apiService: AuthService,
    private val tokenManager: TokenManager
) {
    suspend fun login(username: String, password: String): Boolean {
        return try {
            val response = apiService.login(LoginRequest(username, password))
            tokenManager.saveToken(response.token)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun logout() {
        tokenManager.clearTokens() // Fixed method name
    }

    fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }

    fun getToken(): String? {
        return tokenManager.getToken()
    }
}