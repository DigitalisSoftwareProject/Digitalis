package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
enum class Status {
    RELEASED,
    REJECTED,
    OPEN,
    AGREED
}