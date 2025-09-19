package com.example.myapplication.model

import kotlinx.serialization.Serializable

import com.example.myapplication.model.Object

@Serializable
sealed class ValueType {
    @Serializable
    data class StringValue(val value: String) : ValueType()

    @Serializable
    data class IntValue(val value: Int) : ValueType()

    @Serializable
    data class DoubleValue(val value: Double) : ValueType()

    @Serializable
    data class DateValue(val value: Long) : ValueType()

    @Serializable
    data class ObjectValue(val value: Object) : ValueType()
}