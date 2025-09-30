package com.example.myapplication.model

import kotlinx.serialization.Serializable
import java.util.Date

data class User (
    val userId: Long,
    val username: String,
    val password: String,
    val firstname: String,
    val lastname: String,
    //long because of the format from the Server
    val birthdate: Long,
    val address: String
)