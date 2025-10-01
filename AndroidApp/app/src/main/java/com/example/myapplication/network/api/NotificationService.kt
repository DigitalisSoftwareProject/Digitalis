package com.example.myapplication.network.api

import com.example.myapplication.model.Form
import com.example.myapplication.model.Notification
import retrofit2.http.GET
import retrofit2.http.Path

interface NotificationService {
    //alle Nachrichten von einem User bekommen
    @GET("api/user/postfach/{username}")
    suspend fun getAllNotificationsByName(@Path("username") username: String): List<Notification>
}