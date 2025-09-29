package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import java.util.Date


@Entity(tableName = "dataObjects")
data class DataObject (
    @PrimaryKey
    val dataObjectId: Long,
    val creationDate: Date,
    val user: User,
    val form: Form,
    val dataObjectAttributes: List<DataObjectAttribute>,
    val status: Status
)