package com.example.myapplication.model

data class Object (
    val objectId: Int,
    val userName: String,
    val form: Form,
    //liste an Pairs mit name und wert
    //Any = belibiger Datentyp
    val values: List<Pair<String, Any>>
)