package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable


//data class -Klasse zum halten von Datan. es werden auto. methoden generiert
data class Attribute (
    //val - fester wert
    //var - veränderbar
    @PrimaryKey
    val attributeId: Long,
    val name: String,
    val required: Boolean,
    //val type: AttributeType,
    val trigger: Trigger
)

