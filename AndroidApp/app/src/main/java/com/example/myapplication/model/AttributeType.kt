package com.example.myapplication.model

import kotlinx.serialization.Serializable

//types a Value can have
@Serializable
enum class AttributeType {
    STRING,
    INTEGER,
    DOUBLE,
    DATE,
    REFERENCE
}

fun String.toAttributeType() = AttributeType.STRING
fun Int.toAttributeType() = AttributeType.INTEGER
fun Double.toAttributeType() = AttributeType.DOUBLE
fun java.util.Date.toAttributeType() = AttributeType.DATE
fun Long.toAttributeType() = AttributeType.REFERENCE
