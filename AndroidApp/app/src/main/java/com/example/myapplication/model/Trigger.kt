package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class Trigger (
    val triggerID: Long,
    val conditiontype: Conditiontype,
    val rightCondition: String,
    val action : Action
)