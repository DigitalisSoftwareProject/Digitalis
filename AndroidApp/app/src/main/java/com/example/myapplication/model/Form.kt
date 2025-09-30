package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "forms")
data class Form (
    @PrimaryKey
    @SerializedName("formId")
    val formId: Long,

    @SerializedName("formName")
    val formName: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("attributeList")
    val attributeList: List<Attribute>
)