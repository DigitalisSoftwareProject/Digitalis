package com.example.myapplication.data

//Neu ich möchte es ausschliesen das die anderen kollideren mit etwas

import com.example.myapplication.model.DataValue

interface FormEditRepository {
    suspend fun saveValues(id: Long, values: List<DataValue>)
    suspend fun synchronizeObject(id: Long)
}