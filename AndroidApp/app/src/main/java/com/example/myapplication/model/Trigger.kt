package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class Trigger (
    val triggerId: Long,
    val conditiontype: Conditiontype,
    val rightCondition: String,
    val action : String
)