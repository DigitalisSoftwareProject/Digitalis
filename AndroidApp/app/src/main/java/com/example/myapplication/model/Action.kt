package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
enum class Action {
    NOTIFICATION,
    REJECTION
}