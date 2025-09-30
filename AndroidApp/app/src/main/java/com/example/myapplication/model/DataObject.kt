package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

data class DataValue(
    @SerializedName("key")
    val key: String,

    @SerializedName("value")
    val value: ValueType
)

@Entity(tableName = "objects")
data class DataObject(
    @PrimaryKey
    @SerializedName("dataObjectId")
    val dataObjectId: Long,

    @SerializedName("userName")
    val userName: String,

    @SerializedName("form")
    val form: Form,

    @SerializedName("values")
    val values: List<DataValue>
)