package com.example.myapplication.network.api

import com.example.myapplication.model.DataObject
import retrofit2.http.GET
import retrofit2.http.Path


//Definition von Api Calls ans backend, als funktionen
interface DataObjectService {
    @GET("api/dataObjects")
    suspend fun getAllDataObjects(): DataObject

    @GET("api/search/{id}")
    suspend fun getDataObjectsById(@Path("id") id: Int): List<DataObject>
}