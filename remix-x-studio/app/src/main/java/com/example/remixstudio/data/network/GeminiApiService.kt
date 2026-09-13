package com.example.remixstudio.data.network

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * GeminiApiService
 *
 * Retrofit REST API interface for Gemini AI model endpoint integration.
 */
interface GeminiApiService {

    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiGenerateRequest
    ): GeminiGenerateResponse
}
