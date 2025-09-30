package com.example.myapplication.network.api

import com.example.myapplication.model.DataObject
import com.example.myapplication.model.DataValue
import com.example.myapplication.model.Form
import com.example.myapplication.model.ValueType
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path


//Definition von Api Calls ans backend, als funktionen
interface DataObjectService {
    @GET("/api/user/objekte/oeffentlich")
    suspend fun getAllNetworkDataObjects(): List<DataObject>

    @GET("api/dataObject/search/{id}")
    suspend fun getDataObjectsById(@Path("id") id: Long): DataObject

//API Service noch hinzufügen
    @PUT("objects/{id}/values")
    suspend fun updateValues(
        @Path("id") id: Long,
        @Body values: List<DataValue>
    )


//APi calls für den Fromfill out
    @PUT("api/dataObject/{id}")
    suspend fun updateDataObject(
        dataObjectId: Long,
        userName: String,
        form: Form,
        values: List<Pair<String, ValueType>>
    )


}