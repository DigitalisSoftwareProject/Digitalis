package com.example.myapplication.network.api

import androidx.room.Dao
import com.example.myapplication.model.Form
import retrofit2.http.GET
import retrofit2.http.Path


interface FormService {
    @GET("/api/user/meldeformulare")
    suspend fun getAllForms(): List<Form>

    @GET("api/Forms/{id}")
    suspend fun getFormById(@Path("id") id: Long): Form
}