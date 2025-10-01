package com.example.myapplication.model

import kotlinx.serialization.Serializable

//action that happens when a Trigger catches
@Serializable
enum class Action {
    NOTIFICATION,
    REJECTION
}