package com.example.myapplication.di


import android.content.Context
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

import kotlinx.serialization.json.Json
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

import com.example.myapplication.network.api.ObjectService
import com.example.myapplication.persistence.dao.ObjectDao
import com.example.myapplication.persistence.ObjectDatabase
import com.example.myapplication.data.ObjectRepository

@Serializable
//data class -Klasse zum halten von Datan. es werden auto. methoden generiert
data class Attribute (
    @PrimaryKey
    //val - fester wert
    //var - veränderbar
    val name: String,
    val required: Boolean
)

interface AppContainer {
    val objectRepository: ObjectRepository
}


//ToDo
//DefaultAppContainer

class DefaultAppContainer(private val context: Context) : de.cau.inf.se.sopro.di.AppContainer {

    // This is the default URL of the web backend running locally on the host.
    private val BASE_URL_LOCALHOST = "http://localhost:8080"

    // The Android App running within the emulator can access the web backend
    // running locally on the same host via the loopback address 10.0.2.2
    private val BASE_URL_LOOPBACK_FOR_EMULATOR = "http://10.0.2.2:8080"

    // Set the currently used web backend URL
    private val USED_URL = BASE_URL_LOOPBACK_FOR_EMULATOR


    // Create instancAe of OkHttpClient with interceptor that adds
    // credentials for HTTP Basic Authentication to each request
    var authClient: OkHttpClient =
        OkHttpClient().newBuilder().addInterceptor(Interceptor { chain: Interceptor.Chain? ->
            val originalRequest: Request = chain!!.request()
            val builder: Request.Builder = originalRequest.newBuilder().header(
                "Authorization",
                Credentials.basic("admin", "password")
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
    private val retrofitService: ObjectService by lazy {
        retrofit.create(ObjectService::class.java)
    }

    private val objectDao: ObjectDao = ObjectDatabase.getDatabase(context).objectDao()

    override val bookRepository: ObjectRepository by lazy {
        DefaultObjectRepository(objectDao, retrofitService)
    }

    //Problem


}
