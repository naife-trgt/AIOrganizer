package com.example.aiorganizer.data.ai.openai

data class OpenAIResponseResult(
    val output: List<OpenAIOutput> = emptyList()
)

data class OpenAIOutput(
    val content: List<OpenAIContent> = emptyList()
)

data class OpenAIContent(
    val type: String? = null,
    val text: String? = null
)