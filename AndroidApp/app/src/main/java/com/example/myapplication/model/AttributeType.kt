package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
enum class AttributeType {
    STRING,
    INTEGER,
    DOUBLE,
    DATE
}

fun String.toAttributeType() = AttributeType.STRING
fun Int.toAttributeType() = AttributeType.INTEGER
fun Double.toAttributeType() = AttributeType.DOUBLE
fun java.util.Date.toAttributeType() = AttributeType.DATE
