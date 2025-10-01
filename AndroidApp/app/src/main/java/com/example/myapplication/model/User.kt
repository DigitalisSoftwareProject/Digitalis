package com.example.myapplication.model

import kotlinx.serialization.Serializable
import java.util.Date

data class User (
    val userId: Long,
    val username: String,
    val password: String,
    val firstname: String,
    val lastname: String,
    val birthdate: Long,
    val address: String
)