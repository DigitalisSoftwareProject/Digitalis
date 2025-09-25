package com.example.myapplication.model

data class LoginResponse(
    val token: String,
    val userId: Int,
    val message: String,
    val username: String,
    val status: String
)