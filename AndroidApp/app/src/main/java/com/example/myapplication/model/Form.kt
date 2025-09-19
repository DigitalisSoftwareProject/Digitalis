package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class Form (
    val formId: Int,
    val formName: String,
    val description: String,
    //unveränderbare Liste mit Elementen von typ Attribut
    val attributeList: List<Attribute>
)