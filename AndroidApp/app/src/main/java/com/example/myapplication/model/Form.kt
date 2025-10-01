package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

//A Form for Creating new DataObjects
@Entity(tableName = "forms")
data class Form (
    @PrimaryKey
    val formId: Long,
    val name: String,
    val description: String,
    @SerializedName("attributes")
    val attributeList: List<Attribute> = emptyList(),
    val trigger: List<Trigger> = emptyList()
)