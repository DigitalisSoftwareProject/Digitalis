package com.example.myapplication.network.api

import androidx.room.Dao
import com.example.myapplication.model.Form
import retrofit2.http.GET
import retrofit2.http.Path


interface FormService {
    @GET("/api/user/meldeformulare")
    suspend fun getAllForms(): List<Form>

    @GET("api/user/meldeformulare/{formname}")
    suspend fun getFormById(@Path("formname") formname: String): Form
}
