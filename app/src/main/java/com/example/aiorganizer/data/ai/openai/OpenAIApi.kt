package com.example.aiorganizer.data.ai.openai

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface OpenAIApi {

    @Headers("Content-Type: application/json")
    @POST("v1/responses")
    suspend fun classifyFile(
        @Body request: OpenAIResponseRequest
    ): OpenAIResponseResult
}