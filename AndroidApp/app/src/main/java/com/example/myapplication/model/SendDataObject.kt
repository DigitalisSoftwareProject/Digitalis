package com.example.myapplication.model

data class SendDataObject (
    val creationDate: Long,
    val objectAttributes: List<SendDataObjectAttributes>,
    val status: Status,
)