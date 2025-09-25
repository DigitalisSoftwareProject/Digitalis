package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient




@Serializable
@Entity(tableName = "objects")
data class DataObject (
    @PrimaryKey val dataObjectId: Long,
    val userName: String,
    val form: Form,
    //liste an Pairs mit name und wert
    //Any = belibiger Datentyp
    val values: List<Pair<String, ValueType>>,
    @Transient
    val needsSyncUpdate: Boolean = false
)


