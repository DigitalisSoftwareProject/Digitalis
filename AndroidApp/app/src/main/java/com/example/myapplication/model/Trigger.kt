package com.example.myapplication.model

data class Trigger (
    val triggerId: Long,
    val conditiontype: Conditiontype,
    val rightCondition: String,
    val action : String
)