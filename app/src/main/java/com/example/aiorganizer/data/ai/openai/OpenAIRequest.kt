package com.example.aiorganizer.data.ai.openai

data class OpenAIRequest(
    val model: String,
    val messages: List<Message>
)

data class Message(
    val role: String,
    val content: String
)