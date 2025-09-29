package com.example.myapplication.network.api

import com.example.myapplication.model.LoginRequest
import com.example.myapplication.model.LoginResponse
import com.example.myapplication.model.RegistrationRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("api/login")
    suspend fun login(@Body loginRequest: LoginRequest): LoginResponse

    @POST("api/registrieren")
    suspend fun register(@Body registerRequest: RegistrationRequest): LoginResponse
}