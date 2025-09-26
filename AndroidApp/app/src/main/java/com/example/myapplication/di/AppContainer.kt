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


interface AppContainer {
    val dataObjectRepository: DataObjectRepository
}


class DefaultAppContainer(private val context: Context) : com.example.myapplication.di.AppContainer {

    private val tokenManager = NetworkModule.provideTokenManager(context)
    private val okHttpClient = NetworkModule.provideOkHttpClient(tokenManager)
    private val retrofit = NetworkModule.provideRetrofit(okHttpClient)

    private val retrofitService: DataObjectService by lazy {
        NetworkModule.provideDataObjectService(retrofit)
    }

    private val dataObjectDao: DataObjectDao = DataObjectDatabase.getDatabase(context).dataObjectDao()

    override val dataObjectRepository: DataObjectRepository by lazy {
        DefaultDataObjectRepository(dataObjectDao, retrofitService)
    }


    /*

    // This is the default URL of the web backend running locally on the host.
    private val BASE_URL_LOCALHOST = "http://10.0.2.2:8080/" // Android Emulator → localhost
    //private val BASE_URL_LOCAfLHOST = "http://134.245.1.240:1100" //Uni Server

    // The Android App running within the emulator can access the web backend
    // running locally on the same host via the loopback address 10.0.2.2
    private val BASE_URL_LOOPBACK_FOR_EMULATOR = "http://10.0.2.2:8080"

    // Set the currently used web backend URL
    private val USED_URL = BASE_URL_LOOPBACK_FOR_EMULATOR


    // Create instancAe of OkHttpClient with interceptor that adds
    // credentials for HTTP Basic Authentication to each request


    /**/


    var authClient: OkHttpClient =
        OkHttpClient().newBuilder().addInterceptor(Interceptor { chain: Interceptor.Chain? ->
            val originalRequest: Request = chain!!.request()
            val builder: Request.Builder = originalRequest.newBuilder().header(
                "Authorization",
                Credentials.basic("user", "password")
            )
            val newRequest: Request = builder.build()
            chain.proceed(newRequest)
        }).build()


    /**
     * Use the Retrofit builder to build a retrofit object using a kotlinx.serialization converter
     * and a custom OkHttpClient instance
     */
    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        .client(authClient)
        .baseUrl(USED_URL)
        .build()

    /**
     * Retrofit service object for creating api calls
     */
    private val retrofitService: DataObjectService by lazy {
        retrofit.create(DataObjectService::class.java)
    }

    private val dataObjectDao: DataObjectDao = DataObjectDatabase.getDatabase(context).dataObjectDao()

    override val dataObjectRepository: DataObjectRepository by lazy {
        DefaultDataObjectRepository(dataObjectDao, retrofitService) //Problem




    }

    */
}
