package com.example.myapplication.network.api

import com.example.myapplication.model.DataObject
import com.example.myapplication.model.Form
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path


//Definition von Api Calls ans backend, als funktionen
interface DataObjectService {
    //alle Öffentlichen Objekte
    @GET("/api/user/objekte/oeffentlich")
    suspend fun getAllDataObjects(): List<DataObject>

    //ein Objekt anhand seiner Id
    @GET("api/dataObject/search/{id}")
    suspend fun getDataObjectById(@Path("id") id: Long): DataObject

    //alle Objekte des Users
    @GET("/api/user/objekte/eigene")
    suspend fun getDataObjectsByUserName(@Path("username") username: String): List<DataObject>

    //Revisionanlegen
    @PUT("api/user/objekt/{id}/revision")
    suspend fun updateDataObject(@Path("id") id: Long, @Body dataObject: DataObject): DataObject

    //neues Objekt anmelden
    @PUT("api/user/meldeformulare/{formName}")
    suspend fun createDataObject(@Path("formName")@Body dataObject: DataObject): DataObject


}