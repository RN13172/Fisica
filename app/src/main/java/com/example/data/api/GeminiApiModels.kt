package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @field:Json(name = "contents") val contents: List<GeminiContent>,
    @field:Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null,
    @field:Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @field:Json(name = "parts") val parts: List<GeminiPart>,
    @field:Json(name = "role") val role: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @field:Json(name = "text") val text: String? = null,
    @field:Json(name = "inlineData") val inlineData: GeminiInlineData? = null
)

@JsonClass(generateAdapter = true)
data class GeminiInlineData(
    @field:Json(name = "mimeType") val mimeType: String,
    @field:Json(name = "data") val data: String
)

@JsonClass(generateAdapter = true)
data class ChronologyStep(
    @field:Json(name = "num") val num: Int,
    @field:Json(name = "title") val title: String,
    @field:Json(name = "subtitle") val subtitle: String,
    @field:Json(name = "explanation") val explanation: String,
    @field:Json(name = "icon") val icon: String
)

@JsonClass(generateAdapter = true)
data class ChronologyDiagram(
    @field:Json(name = "title") val title: String,
    @field:Json(name = "steps") val steps: List<ChronologyStep>,
    @field:Json(name = "chronologySummary") val chronologySummary: String
)

@JsonClass(generateAdapter = true)
data class DclForce(
    @field:Json(name = "name") val name: String,
    @field:Json(name = "angle") val angle: Int,
    @field:Json(name = "magnitude") val magnitude: String,
    @field:Json(name = "description") val description: String
)

@JsonClass(generateAdapter = true)
data class DclDiagram(
    @field:Json(name = "objectName") val objectName: String,
    @field:Json(name = "inclinationAngle") val inclinationAngle: Int = 0,
    @field:Json(name = "forces") val forces: List<DclForce>,
    @field:Json(name = "dclSummary") val dclSummary: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @field:Json(name = "temperature") val temperature: Double? = null,
    @field:Json(name = "responseMimeType") val responseMimeType: String? = null,
    @field:Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @field:Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @field:Json(name = "content") val content: GeminiContent? = null,
    @field:Json(name = "finishReason") val finishReason: String? = null
)

// Model for structured JSON AI Quiz problems that we can dynamically generate and present
@JsonClass(generateAdapter = true)
data class GeneratedQuiz(
    @field:Json(name = "question") val question: String,
    @field:Json(name = "options") val options: List<String>,
    @field:Json(name = "correctOptionIndex") val correctOptionIndex: Int,
    @field:Json(name = "explanation") val explanation: String,
    @field:Json(name = "everydayExample") val everydayExample: String
)

// Model for structured JSON Physic Exercise with free-text response
@JsonClass(generateAdapter = true)
data class GeneratedPhysicsExercise(
    @field:Json(name = "situation") val situation: String,
    @field:Json(name = "correctAnswerExplanation") val correctAnswerExplanation: String,
    @field:Json(name = "hint") val hint: String
)

// Model for structured JSON Challenge Exercises matching the active roadmap path
@JsonClass(generateAdapter = true)
data class GeneratedChallengeExercise(
    @field:Json(name = "question") val question: String,
    @field:Json(name = "options") val options: List<String>,
    @field:Json(name = "correctOptionIndex") val correctOptionIndex: Int,
    @field:Json(name = "conceptsTested") val conceptsTested: String,
    @field:Json(name = "explanation") val explanation: String,
    @field:Json(name = "everydayExample") val everydayExample: String
)
