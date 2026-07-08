package com.example.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Path
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse

    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContentWithModel(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

suspend fun GeminiApiService.generateContentWithRetry(
    apiKey: String,
    request: GeminiRequest,
    models: List<String> = listOf("gemini-2.5-flash")
): GeminiResponse {
    var lastException: Exception? = null
    for (model in models) {
        var attempt = 1
        val maxAttempts = if (model == "gemini-2.5-flash") 3 else 1
        var delayMs = 1500L
        while (attempt <= maxAttempts) {
            try {
                return if (model == "gemini-2.5-flash") {
                    this.generateContent(apiKey, request)
                } else {
                    this.generateContentWithModel(model, apiKey, request)
                }
            } catch (e: Exception) {
                lastException = e
                val isTransient = e is java.io.IOException || 
                                 (e is retrofit2.HttpException && (e.code() == 503 || e.code() == 504 || e.code() == 429))
                
                if (isTransient) {
                    if (e is retrofit2.HttpException && e.code() == 429) {
                        break
                    }
                }

                if (isTransient && attempt < maxAttempts) {
                    kotlinx.coroutines.delay(delayMs)
                    delayMs *= 2
                    attempt++
                } else {
                    break
                }
            }
        }
        if (lastException is retrofit2.HttpException && (lastException as retrofit2.HttpException).code() == 429) {
            throw lastException
        }
    }
    throw lastException ?: Exception("Error de red/API temporal de Gemini")
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    val geminiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    val generalMoshi: Moshi get() = moshi
}

