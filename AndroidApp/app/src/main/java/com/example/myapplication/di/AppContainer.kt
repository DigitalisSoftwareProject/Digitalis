package com.example.myapplication.di

import android.content.Context
import kotlinx.serialization.json.Json
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.persistence.dao.DataObjectDao
import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.data.DefaultDataObjectRepository
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.persistence.DataObjectDatabase
import com.example.myapplication.data.UserRepository

interface AppContainer {
    val dataObjectRepository: DataObjectRepository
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

    private val dataObjectDao: DataObjectDao = DataObjectDatabase.getDatabase(context).dataObjectDao()

    override val dataObjectRepository: DataObjectRepository
        get() = DefaultDataObjectRepository(dataObjectDao, getDataObjectService())

    override val userRepository: UserRepository by lazy {
        UserRepository(context, getTokenManager())  // Use getTokenManager() instead of tokenManager
    }
}