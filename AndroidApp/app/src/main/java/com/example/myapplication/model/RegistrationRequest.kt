package com.example.myapplication.model

data class RegistrationRequest(
    val username: String,
    val password: String,
    val firstname: String,
    val lastname: String,
    val address : String,
    val birthdate : String
)