package com.example.myapplication.di

import android.content.Context
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.data.DefaultDataObjectRepository
import com.example.myapplication.data.DefaultFormRepository
import com.example.myapplication.data.FormRepository
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.data.UserRepository
import com.example.myapplication.network.api.FormService

interface AppContainer {
    val dataObjectRepository: DataObjectRepository
    val formRepository: FormRepository
    val userRepository: UserRepository  // Add this to the interface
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

    override val dataObjectRepository: DataObjectRepository
        get() = DefaultDataObjectRepository(getDataObjectService())

    override val formRepository: FormRepository
        get() = DefaultFormRepository(getFormService())

    override val userRepository: UserRepository by lazy {
        UserRepository(context, getTokenManager())  // Use getTokenManager() instead of tokenManager
    }
}