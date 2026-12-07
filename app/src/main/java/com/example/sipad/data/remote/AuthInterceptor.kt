package com.example.sipad.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = AuthTokenManager.getToken()

        val newRequest = originalRequest.newBuilder().apply {
            if (!token.isNullOrBlank()) {
                addHeader("Authorization", "Bearer $token")
            }

            addHeader("Accept", "application/json")
        }.build()

        return chain.proceed(newRequest)
    }
}