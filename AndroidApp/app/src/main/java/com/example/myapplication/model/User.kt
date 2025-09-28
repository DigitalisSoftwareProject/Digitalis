package com.example.myapplication.model

import java.util.Date

data class User (
    val userId: Long,
    val username: String,
    val password: String,
    val firstname: String,
    val lasname: String,
    val birthdate: Date,
    val address: String
)