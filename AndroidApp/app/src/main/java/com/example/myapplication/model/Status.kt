package com.example.myapplication.model

import kotlinx.serialization.Serializable

//the status of a DataObject
@Serializable
enum class Status {
        //public
    RELEASED,
    REJECTED,
        //initial State
    OPEN,
    AGREED
}