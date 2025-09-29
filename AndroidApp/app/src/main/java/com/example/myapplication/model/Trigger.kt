package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class Trigger (
    val leftCondition: String,
    val rightCondition: String,
)


