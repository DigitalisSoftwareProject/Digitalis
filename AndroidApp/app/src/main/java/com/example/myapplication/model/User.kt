package com.example.myapplication.model

import java.util.Date

data class User (
    val userName: String,
    val password: String,
    val userID: Long,
    val firstName: String,
    val lastName: String,
    val birthdate: Date,
    val address: String,
)