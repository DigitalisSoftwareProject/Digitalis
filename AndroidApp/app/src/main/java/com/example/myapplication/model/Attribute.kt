package com.example.myapplication.model

import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
//data class -Klasse zum halten von Datan. es werden auto. methoden generiert
data class Attribute (
    @PrimaryKey
    //val - fester wert
    //var - veränderbar
    val name: String,
    val required: Boolean
)

