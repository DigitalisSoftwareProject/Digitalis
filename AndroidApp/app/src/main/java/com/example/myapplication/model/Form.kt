package com.example.myapplication.model

data class Form (
    val formId: Int,
    val name: String,
    val description: String,
    //unveränderbare Liste mit Elementen von typ Attribut
    val attributeList: List<Attribute>
)