package com.example.remixstudio.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Kotlin Serialization Data Models for Gemini REST API
 */
@Serializable
data class GeminiPart(
    @SerialName("text") val text: String
)

@Serializable
data class GeminiContent(
    @SerialName("parts") val parts: List<GeminiPart>,
    @SerialName("role") val role: String = "user"
)

@Serializable
data class GeminiGenerateRequest(
    @SerialName("contents") val contents: List<GeminiContent>
)

@Serializable
data class GeminiCandidate(
    @SerialName("content") val content: GeminiContent? = null,
    @SerialName("finishReason") val finishReason: String? = null
)

@Serializable
data class GeminiGenerateResponse(
    @SerialName("candidates") val candidates: List<GeminiCandidate>? = null
)
