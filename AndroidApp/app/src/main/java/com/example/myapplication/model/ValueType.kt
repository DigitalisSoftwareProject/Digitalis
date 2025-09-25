package com.example.myapplication.model

import kotlinx.serialization.Serializable
import java.util.Date

import com.example.myapplication.model.DataObject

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

    //@Serializable
    //data class ObjectValue(val value: DataObject) : ValueType()
}

fun String.toValueType() = ValueType.StringValue(this)
fun Int.toValueType() = ValueType.IntValue(this)
fun Double.toValueType() = ValueType.DoubleValue(this)
fun Date.toValueType() = ValueType.DateValue(this.time)
//fun DataObject.toValueType() = ValueType.ObjectValue(this)

// OPTIONAL: Also add conversion back to actual values
fun ValueType.toActualValue(): Any = when (this) {
    is ValueType.StringValue -> value
    is ValueType.IntValue -> value
    is ValueType.DoubleValue -> value
    is ValueType.DateValue -> Date(value)
    //is ValueType.ObjectValue -> value
}