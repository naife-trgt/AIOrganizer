package com.example.aiorganizer.data.ai.openai

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object OpenAIService {

    private const val API_KEY = "YOUR_API_KEY_HERE"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .addInterceptor { chain ->

            val request = chain.request().newBuilder()
                .addHeader(
                    "Authorization",
                    "Bearer $API_KEY"
                )
                .build()

            chain.proceed(request)
        }
        .build()

    val api: OpenAIApi by lazy {

        Retrofit.Builder()
            .baseUrl("https://api.openai.com/")
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(OpenAIApi::class.java)
    }
}