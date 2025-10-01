package com.example.myapplication.model

import kotlinx.serialization.Serializable

//One Attribute of a dataObject that holds data
@Serializable
data class DataObjectAttribute (
    val objectAttributeId: Long,
    val name: String,
    val attributevalue: String,
    val attributeType: AttributeType
)

fun DataObjectAttribute.getActualValue(): Any = when (this.attributeType) {
    AttributeType.STRING -> attributevalue
    AttributeType.INTEGER -> attributevalue.toInt()
    AttributeType.DOUBLE -> attributevalue.toDouble()
    AttributeType.DATE -> java.util.Date(attributevalue.toLong())
    AttributeType.REFERENCE -> attributeType
}

fun createStringAttribute(id: Long, name: String, value: String) =
    DataObjectAttribute(id, name, value, AttributeType.STRING)

fun createIntAttribute(id: Long, name: String, value: Int) =
    DataObjectAttribute(id, name, value.toString(), AttributeType.INTEGER)

fun createDoubleAttribute(id: Long, name: String, value: Double) =
    DataObjectAttribute(id, name, value.toString(), AttributeType.DOUBLE)

fun createDateAttribute(id: Long, name: String, value: java.util.Date) =
    DataObjectAttribute(id, name, value.time.toString(), AttributeType.DATE)

fun createRefernceAttribute(id: Long, name: String, value: Long) =
    DataObjectAttribute(id, name, value.toString(), AttributeType.REFERENCE)