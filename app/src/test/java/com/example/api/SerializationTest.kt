package com.example.api

import org.junit.Test
import com.example.data.api.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class SerializationTest {
    @Test
    fun testSerialization() {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = "Hola"))
                )
            ),
            generationConfig = GeminiGenerationConfig(maxOutputTokens = 10)
        )
        val json = moshi.adapter(GeminiRequest::class.java).toJson(request)
        println("Generated JSON: $json")
    }
}
