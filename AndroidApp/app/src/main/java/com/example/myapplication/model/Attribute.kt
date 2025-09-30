package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

import com.google.gson.annotations.SerializedName

data class Attribute(
    @SerializedName("name")
    val name: String,

    @SerializedName("value")  // oder wie auch immer das Feld heißt
    val value: ValueType,

    @SerializedName("required")
    val required: Boolean
)

