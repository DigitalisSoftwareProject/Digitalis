package com.example.myapplication.network

import android.content.Context
import com.example.myapplication.data.ConfigRepository
import com.example.myapplication.data.TokenManager
import com.example.myapplication.network.api.AuthService
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.network.api.FormService
import com.example.myapplication.network.api.NotificationService
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {
    private var configRepository: ConfigRepository? = null

    // Default URL when nothing is configured
    private const val DEFAULT_BASE_URL = "http://134.245.1.240:1100/"
    //private const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"

    fun initialize(context: Context) {
        configRepository = ConfigRepository(context)
        android.util.Log.d("NetworkModule", "Initialized with context")
    }

    fun provideTokenManager(context: Context): TokenManager {
        return TokenManager(context)
    }

    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient {
        val baseUrl = getBaseUrl()

        android.util.Log.d("NetworkModule", "=== Creating Fresh OkHttpClient ===")
        android.util.Log.d("NetworkModule", "Using baseUrl: $baseUrl")

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(JwtInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            // Fresh connection pool each time - no connection reuse
            .connectionPool(ConnectionPool(0, 1, TimeUnit.NANOSECONDS))
            .dns(Dns.SYSTEM)
            .build()
    }

    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val baseUrl = getBaseUrl()

        android.util.Log.d("NetworkModule", "=== Creating Fresh Retrofit ===")
        android.util.Log.d("NetworkModule", "Using baseUrl: $baseUrl")

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private fun getBaseUrl(): String {
        val url = configRepository?.getBaseUrl() ?: DEFAULT_BASE_URL
        android.util.Log.d("NetworkModule", "getBaseUrl() returning: $url")
        return url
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

    fun provideNotificationService(retrofit: Retrofit): NotificationService {
        return retrofit.create(NotificationService::class.java)
    }

    fun updateBaseUrl(newBaseUrl: String) {
        android.util.Log.d("NetworkModule", "=== Updating Base URL ===")
        android.util.Log.d("NetworkModule", "Old URL: ${configRepository?.getBaseUrl()}")
        android.util.Log.d("NetworkModule", "New URL: $newBaseUrl")

        configRepository?.updateBaseUrl(newBaseUrl)

        val savedUrl = configRepository?.getBaseUrl()
        android.util.Log.d("NetworkModule", "Saved URL: $savedUrl")
    }

    fun getCurrentBaseUrl(): String {
        return getBaseUrl()
    }

    // Method to get a completely fresh AuthService
    fun getFreshAuthService(context: Context): AuthService {
        android.util.Log.d("NetworkModule", "=== Creating FRESH AuthService ===")

        val tokenManager = provideTokenManager(context)
        val freshOkHttpClient = provideOkHttpClient(tokenManager)
        val freshRetrofit = provideRetrofit(freshOkHttpClient)

        return provideAuthService(freshRetrofit)
    }

    // Method to get a completely fresh DataObjectService
    fun getFreshDataObjectService(context: Context): DataObjectService {
        android.util.Log.d("NetworkModule", "=== Creating FRESH DataObjectService ===")

        val tokenManager = provideTokenManager(context)
        val freshOkHttpClient = provideOkHttpClient(tokenManager)
        val freshRetrofit = provideRetrofit(freshOkHttpClient)

        return provideDataObjectService(freshRetrofit)
    }

    fun debugNetworkState(): String {
        return """
            Current Base URL: ${getCurrentBaseUrl()}
            Config Repository: ${if (configRepository != null) "Initialized" else "Null"}
            Default URL: $DEFAULT_BASE_URL
        """.trimIndent()
    }

    /*
    // Test method to verify URL changes work
    fun testUrlChanges() {
        android.util.Log.d("NetworkModule", "=== Testing URL Changes ===")
        android.util.Log.d("NetworkModule", "Initial URL: ${getCurrentBaseUrl()}")

        updateBaseUrl("http://134.245.1.240:1109/")
        android.util.Log.d("NetworkModule", "After setting 1109: ${getCurrentBaseUrl()}")

        updateBaseUrl("http://134.245.1.240:1100/")
        android.util.Log.d("NetworkModule", "After setting 1100: ${getCurrentBaseUrl()}")
    }

     */
}