package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
enum class Conditiontype {
    GREATER,
    SMALER,
    EQUAL,
    NOT_EQUAL,
    CONTAINS,
    NOT_CONTAINS,
}