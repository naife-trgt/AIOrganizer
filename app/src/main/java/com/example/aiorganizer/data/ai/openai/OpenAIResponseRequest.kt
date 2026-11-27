package com.example.aiorganizer.data.ai.openai

data class OpenAIResponseRequest(
    val model: String,
    val input: List<InputItem>,
    val max_output_tokens: Int = 80,
    val temperature: Double = 0.1
)

data class InputItem(
    val role: String,
    val content: List<ContentItem>
)

data class ContentItem(
    val type: String,

    val text: String? = null,

    val image_url: String? = null
)