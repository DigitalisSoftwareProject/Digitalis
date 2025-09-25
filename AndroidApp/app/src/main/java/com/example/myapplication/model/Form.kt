package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "forms")
data class Form (
    @PrimaryKey val formId: Long,
    val formName: String,
    val description: String,
    //unveränderbare Liste mit Elementen von typ Attribut
    val attributeList: List<Attribute>
)