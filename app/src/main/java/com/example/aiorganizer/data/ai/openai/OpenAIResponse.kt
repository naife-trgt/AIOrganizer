package com.example.aiorganizer.data.ai.openai

data class OpenAIResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: ResponseMessage
)

data class ResponseMessage(
    val content: String
)