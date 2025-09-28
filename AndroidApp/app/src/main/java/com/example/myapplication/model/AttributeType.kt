package com.example.myapplication.model

import kotlinx.serialization.Serializable
import java.util.Date

@Serializable
sealed class AttributeType {
    @Serializable
    data class StringValue(val value: String) : AttributeType()

    @Serializable
    data class IntValue(val value: Int) : AttributeType()

    @Serializable
    data class DoubleValue(val value: Double) : AttributeType()

    @Serializable
    data class DateValue(val value: Long) : AttributeType()

    //@Serializable
    //data class ObjectValue(val value: DataObject) : ValueType()
}

fun String.toValueType() = AttributeType.StringValue(this)
fun Int.toValueType() = AttributeType.IntValue(this)
fun Double.toValueType() = AttributeType.DoubleValue(this)
fun Date.toValueType() = AttributeType.DateValue(this.time)
//fun DataObject.toValueType() = ValueType.ObjectValue(this)

// OPTIONAL: Also add conversion back to actual values
fun AttributeType.toActualValue(): Any = when (this) {
    is AttributeType.StringValue -> value
    is AttributeType.IntValue -> value
    is AttributeType.DoubleValue -> value
    is AttributeType.DateValue -> Date(value)
    //is ValueType.ObjectValue -> value
}