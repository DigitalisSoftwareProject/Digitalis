package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "forms")
data class Form (
    @PrimaryKey
    val formId: Long,
    val name: String,
    val description: String
)