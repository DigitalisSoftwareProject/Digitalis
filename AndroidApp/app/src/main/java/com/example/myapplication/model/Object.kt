package com.example.myapplication.model

import androidx.room.Entity
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable


@Serializable
@Entity(tableName = "objects")
data class Object (
    val objectId: Int,
    val userName: String,
    val form: Form,
    //liste an Pairs mit name und wert
    //Any = belibiger Datentyp
    val values: List<Pair<String,@Contextual Any>>
)