package com.remind.assistant.ai

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.remind.assistant.settings.AiSettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class AiClient(private val settings: AiSettingsStore) {

    private val gson = Gson()
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    suspend fun answerQuestions(text: String, answerAll: Boolean): Result<String> = withContext(Dispatchers.IO) {
        if (!settings.isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Add your API key in Settings first."))
        }
        if (text.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("No text to send."))
        }

        val prompt = if (answerAll) {
            """
            Read the text below from a page (quiz, worksheet, or game).
            Find every question you can and answer each one.
            Number your answers clearly (1, 2, 3... up to 10 or more if present).
            If there are no clear questions, summarize the content and give helpful notes.

            TEXT:
            $text
            """.trimIndent()
        } else {
            """
            Read the text below and answer the main question or prompt clearly and concisely.

            TEXT:
            $text
            """.trimIndent()
        }

        runCatching {
            val body = gson.toJson(
                ChatRequest(
                    model = settings.getModel(),
                    messages = listOf(
                        ChatMessage(
                            role = "system",
                            content = "You are a helpful study assistant. Be clear and accurate."
                        ),
                        ChatMessage(role = "user", content = prompt)
                    )
                )
            )

            val url = "${settings.getBaseUrl().trimEnd('/')}/chat/completions"
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer ${settings.getApiKey()}")
                .addHeader("Content-Type", "application/json")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            http.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("API error ${response.code}: $raw")
                }
                val parsed = gson.fromJson(raw, ChatResponse::class.java)
                parsed.choices.firstOrNull()?.message?.content?.trim()
                    ?: error("Empty response from AI provider.")
            }
        }
    }

    private data class ChatRequest(
        val model: String,
        val messages: List<ChatMessage>
    )

    private data class ChatMessage(
        val role: String,
        val content: String
    )

    private data class ChatResponse(
        val choices: List<Choice> = emptyList()
    )

    private data class Choice(
        val message: ChatMessage?
    )
}
