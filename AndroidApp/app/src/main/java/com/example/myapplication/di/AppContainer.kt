package com.example.myapplication.di

import android.content.Context
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.data.DefaultDataObjectRepository
import com.example.myapplication.data.DefaultFormRepository
import com.example.myapplication.data.DefaultNotificationRepository
import com.example.myapplication.data.FormRepository
import com.example.myapplication.data.NotificationRepository
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.data.UserRepository
import com.example.myapplication.network.api.FormService
import com.example.myapplication.network.api.NotificationService

interface AppContainer {
    val dataObjectRepository: DataObjectRepository
    val formRepository: FormRepository
    val userRepository: UserRepository
    val notificationRepository: NotificationRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // Remove cached instances - get fresh ones each time
    private fun getTokenManager() = NetworkModule.provideTokenManager(context)
    private fun getOkHttpClient() = NetworkModule.provideOkHttpClient(getTokenManager())
    private fun getRetrofit() = NetworkModule.provideRetrofit(getOkHttpClient())
    private fun getDataObjectService(): DataObjectService {
        return NetworkModule.provideDataObjectService(getRetrofit())
    }
    private fun getFormService(): FormService {
        return NetworkModule.provideFormService(getRetrofit())
    }

    private fun getNotificationService(): NotificationService {
        return NetworkModule.provideNotificationService(getRetrofit())
    }

    override val dataObjectRepository: DataObjectRepository
        get() = DefaultDataObjectRepository(getDataObjectService())

    override val formRepository: FormRepository
        get() = DefaultFormRepository(getFormService())

    override val userRepository: UserRepository by lazy {
        UserRepository(context, getTokenManager())
    }

    override val notificationRepository: NotificationRepository
        get() = DefaultNotificationRepository(getNotificationService())
}