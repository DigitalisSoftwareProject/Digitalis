package com.example.myapplication.network

import com.example.myapplication.data.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class JwtInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        //get the original Request
        val originalRequest = chain.request()
        //give the original request if you send call login
        if (originalRequest.url.encodedPath.contains("/api/login")) {
            return chain.proceed(originalRequest)
        }
        //give the original request if you call register
        if (originalRequest.url.encodedPath.contains("/api/registrieren")) {
            return chain.proceed(originalRequest)
        }

        val token = tokenManager.getToken()
        //if you have a token
        return if (token != null) {
            //add the Right Header including the token
            val newRequest = originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
            chain.proceed(newRequest)
        } else {
            chain.proceed(originalRequest)
        }
    }
}