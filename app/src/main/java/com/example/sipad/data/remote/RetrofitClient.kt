package com.example.sipad.data.remote

import com.example.sipad.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    val baseUrl: String = BuildConfig.API_BASE_URL

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor())
        .addInterceptor(logging)
        .build()

    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        instance.create(ApiService::class.java)
    }

    /**
     * Rewrites localhost/127.0.0.1 URLs returned by Laravel (e.g. avatar links)
     * to match the configured Android API_BASE_URL (such as 10.0.2.2:8000 on emulator).
     */
    fun resolveBackendUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) return null

        val normalizedBase = baseUrl.trimEnd('/')
        if (trimmed.startsWith("/")) {
            return "$normalizedBase$trimmed"
        }

        val localOriginPattern = Regex("^https?://(localhost|127\\.0\\.0\\.1)(:\\d+)?")
        return if (localOriginPattern.containsMatchIn(trimmed)) {
            trimmed.replaceFirst(localOriginPattern, normalizedBase)
        } else {
            trimmed
        }
    }
}
