package com.example.myapplication.network.api

import com.example.myapplication.model.DataObject
import com.example.myapplication.model.Form
import com.example.myapplication.model.SendDataObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path


//Definition von Api Calls ans backend, als funktionen
interface DataObjectService {
    //alle Öffentlichen Objekte
    @GET("/api/user/objekte/oeffentlich")
    suspend fun getAllDataObjects(): List<DataObject>

    //ein Objekt
    @GET("api/user/objekte/{id}")
    suspend fun getDataObjectById(@Path("id") id: Long): DataObject

    //alle Objekte des Users
    @GET("/api/user/objekte/eigene")
    suspend fun getMyDataObjects(): List<DataObject>

    //neues Objekt anmelden
    @POST("api/user/meldeformulare/{formName}/{userName}")
    suspend fun createDataObject(
        @Path("formName") formName: String,
        @Path("userName") userName: String,
        @Body dataObject: SendDataObject): Response<Unit>

    //Revisionanlegen
    @PUT("api/user/objekt/revision/{oldId}")
    suspend fun updateDataObject(@Path("oldId") oldId: Long, @Body dataObject: SendDataObject): Response<Unit>
}