package com.example.myapplication.network.api

import androidx.room.Dao
import com.example.myapplication.model.Form
import retrofit2.http.GET
import retrofit2.http.Path


interface FormService {
    //alle Meldeformulare bekommen
    @GET("/api/user/meldeformulare")
    suspend fun getAllForms(): List<Form>

    //ein Meldeformular anhand des Formnames bekommen
    @GET("/api/user/meldeformulare/{formname}")
    suspend fun getFormByName(@Path("formname") formname: String): Form
}
