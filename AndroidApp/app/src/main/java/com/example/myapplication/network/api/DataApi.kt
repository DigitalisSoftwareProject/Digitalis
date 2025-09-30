package com.example.myapplication.network.api

import com.example.myapplication.model.DataObject
import com.example.myapplication.model.DataValue
import retrofit2.http.*

interface DataApi {
    // Beispiel – bitte an dein Backend anpassen
    @GET("objects/{id}")
    suspend fun getObject(@Path("id") id: Long): DataObject

    @PUT("objects/{id}/values")
    suspend fun updateValues(
        @Path("id") id: Long,
        @Body values: List<DataValue>
    )
}
