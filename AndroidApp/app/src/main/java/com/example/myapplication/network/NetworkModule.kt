package com.example.myapplication.network

import android.content.Context
import com.example.myapplication.data.TokenManager
import com.example.myapplication.network.api.AuthService
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.network.api.FormService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {
    fun provideTokenmanager(context: Context): TokenManager {
        return TokenManager(context)
    }

    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(JwtInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://134.245.1.240:1100") //Uni Server
            //.baseUrl("http://10.0.2.2:8080/") // Android Emulator → localhost
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun provideAuthService(retrofit: Retrofit): AuthService {
        return retrofit.create(AuthService::class.java)
    }

    fun provideDataObjectService(retrofit: Retrofit): DataObjectService {
        return retrofit.create(DataObjectService::class.java)
    }

    fun provideFormService(retrofit: Retrofit): FormService {
        return retrofit.create(FormService::class.java)
    }
}

