package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient





@Entity(tableName = "objects")
data class DataObject (
    @PrimaryKey
    val dataObjectId: Long,
    val userName: String,
    val form: Form,
    val values: List<DataValue>,
    val state: String
)

data class DataValue(
    val key: String,
    val value: Any,
)

