package com.example.myapplication.model

//a Attribute for sending to the Server
data class SendDataObjectAttributes(
    val attributeType: AttributeType,
    val attributevalue: String,
    val name: String
)

fun SendDataObjectAttributes.getActualValue(): Any = when (this.attributeType) {  // Use attributeType, not attributeValue
    AttributeType.STRING -> attributevalue
    AttributeType.INTEGER -> attributevalue.toInt()
    AttributeType.DOUBLE -> attributevalue.toDouble()
    AttributeType.DATE -> java.util.Date(attributevalue.toLong())
    AttributeType.REFERENCE -> attributevalue.toLong()
}