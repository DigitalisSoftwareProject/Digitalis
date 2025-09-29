package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
enum class AttributeType {
    STRING,
    INT,
    DOUBLE,
    DATE
}

fun String.toAttributeType() = AttributeType.STRING
fun Int.toAttributeType() = AttributeType.INT
fun Double.toAttributeType() = AttributeType.DOUBLE
fun java.util.Date.toAttributeType() = AttributeType.DATE
