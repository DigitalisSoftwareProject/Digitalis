package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable




/*
@Serializable
@Entity(tableName = "objects")
data class Object (
    @PrimaryKey val objectId: Int,
    val userName: String,
    val form: Form,
    //liste an Pairs mit name und wert
    //Any = belibiger Datentyp
    val values: List<Pair<String, ValueType>>
)

 */

@Serializable
@Entity(tableName = "objects")
data class DataObject (
    @PrimaryKey val objectId: Int,
    val userName: String
    // Temporarily remove form and values to test
)