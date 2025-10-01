package com.example.myapplication.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import java.util.Date

//a dataObject, that holds data
@Entity(tableName = "dataObjects")
data class DataObject (
    @PrimaryKey
    val objectID: Long,
    val creationDate: Long,
    @Embedded
    val user: User? = null,
    val form: Form? = null,
    val objectAttributes: List<DataObjectAttribute>,
    val status: Status
)