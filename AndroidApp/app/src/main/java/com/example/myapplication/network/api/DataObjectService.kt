package com.example.myapplication.network.api

import com.example.myapplication.model.DataObject
import com.example.myapplication.model.Form
import com.example.myapplication.model.ValueType
import retrofit2.http.GET
import retrofit2.http.Path


//Definition von Api Calls ans backend, als funktionen
interface DataObjectService {
    @GET("api/dataObjects")
    suspend fun getAllDataObjects(): DataObject

    @GET("api/search/{id}")
    suspend fun getDataObjectsById(@Path("id") id: Int): List<DataObject>

    suspend fun updateDataObject(
        objectId: Int,
        userName: String,
        form: Form,
        values: List<Pair<String, ValueType>>
    )
}