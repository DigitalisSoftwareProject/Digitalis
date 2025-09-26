package com.example.myapplication.network

import android.content.Context
import com.example.myapplication.data.ConfigRepository
import com.example.myapplication.data.TokenManager
import com.example.myapplication.network.api.AuthService
import com.example.myapplication.network.api.DataObjectService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {
    private var retrofit: Retrofit? = null
    private var currentBaseUrl: String? = null
    private var configRepository: ConfigRepository? = null

    fun initialize(context: Context) {
        configRepository = ConfigRepository(context)
    }

    fun provideTokenManager(context: Context): TokenManager {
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
        val baseUrl = getBaseUrl()

        // Only create new Retrofit instance if URL changed or doesn't exist
        if (retrofit == null || currentBaseUrl != baseUrl) {
            currentBaseUrl = baseUrl
            retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }

        return retrofit!!
    }

    private fun getBaseUrl(): String {
        return configRepository?.getBaseUrl() ?: "http://134.245.1.240:1100/"
    }

    fun provideAuthService(retrofit: Retrofit): AuthService {
        return retrofit.create(AuthService::class.java)
    }

    fun provideDataObjectService(retrofit: Retrofit): DataObjectService {
        return retrofit.create(DataObjectService::class.java)
    }

    // Method to update base URL and recreate Retrofit instance
    fun updateBaseUrl(newBaseUrl: String) {
        configRepository?.updateBaseUrl(newBaseUrl)
        // Force recreation of Retrofit instance
        retrofit = null
        currentBaseUrl = null
    }

    fun getCurrentBaseUrl(): String {
        return getBaseUrl()
    }
}