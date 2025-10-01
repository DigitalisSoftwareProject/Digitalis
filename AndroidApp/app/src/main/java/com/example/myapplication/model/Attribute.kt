package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


//Part of a Form
data class Attribute (
    @PrimaryKey
    val attributeId: Long,
    val name: String,
    val required: Boolean,
    @SerializedName("attributeType")
    val type: AttributeType,
    val trigger: List<Trigger>
)

