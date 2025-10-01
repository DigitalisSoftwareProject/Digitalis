package com.example.myapplication.model

import kotlinx.serialization.Serializable

//relations between trigger and value
@Serializable
enum class Conditiontype {
    GREATER,
    SMALER,
    EQUAL,
    NOT_EQUAL,
    CONTAINS,
    NOT_CONTAINS,
}