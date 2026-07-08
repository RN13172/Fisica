package com.example.api

import org.junit.Test
import com.example.data.api.*
import com.example.BuildConfig
import kotlinx.coroutines.runBlocking

class RetrofitApiTest {
    @Test
    fun testGenerateContent() = runBlocking {
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = "Hola"))
                )
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "System Prompt")))
        )
        try {
            val response = RetrofitClient.geminiService.generateContent(BuildConfig.GEMINI_API_KEY.takeIf { it != "MY_GEMINI_API_KEY" } ?: "INVALID_API_KEY", request)
            println("Success: $response")
        } catch (e: retrofit2.HttpException) {
            println("Error: ${e.code()} - ${e.response()?.errorBody()?.string()}")
        } catch (e: java.lang.Exception) {
            println("Exception: ${e.message}")
        }
    }
}
