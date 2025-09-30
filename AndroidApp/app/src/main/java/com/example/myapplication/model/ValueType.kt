package com.example.myapplication.model

import kotlinx.serialization.Serializable
import java.util.Date

import com.example.myapplication.model.DataObject
import kotlinx.serialization.SerialName


@Serializable
sealed class ValueType {
    @Serializable
    @SerialName("string")
    data class StringValue(val value: String) : ValueType()

    @Serializable
    @SerialName("int")
    data class IntValue(val value: Int) : ValueType()

    @Serializable
    @SerialName("double")
    data class DoubleValue(val value: Double) : ValueType()

    @Serializable
    @SerialName("date")
    data class DateValue(val value: Long) : ValueType() // epochMillis
}

fun String.toValueType() = ValueType.StringValue(this)
fun Int.toValueType() = ValueType.IntValue(this)
fun Double.toValueType() = ValueType.DoubleValue(this)
fun Date.toValueType() = ValueType.DateValue(this.time)

fun ValueType.toActualValue(): Any = when (this) {
    is ValueType.StringValue -> value
    is ValueType.IntValue -> value
    is ValueType.DoubleValue -> value
    is ValueType.DateValue -> Date(value)
}
