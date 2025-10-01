package com.example.myapplication.model

//a DataObject ment for sending to the Server
data class SendDataObject (
    val creationDate: Long,
    val objectAttributes: List<SendDataObjectAttributes>,
    val status: Status,
)