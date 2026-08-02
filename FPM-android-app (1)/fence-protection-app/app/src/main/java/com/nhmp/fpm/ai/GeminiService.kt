package com.nhmp.fpm.ai

import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * AI Backend (FPM.md §2C): Google Gemini 2.5 Flash.
 * If no API key is configured, [enabled] is false and callers must use
 * [FallbackIntelligence] so the app remains fully functional offline.
 */
class GeminiService(private val apiKey: String) {

    val enabled: Boolean = apiKey.isNotBlank()

    private val model by lazy {
        GenerativeModel(modelName = "gemini-2.5-flash", apiKey = apiKey)
    }

    suspend fun generate(prompt: String): String = withContext(Dispatchers.IO) {
        require(enabled) { "Gemini API key not configured" }
        model.generateContent(prompt).text?.trim().orEmpty()
    }
}
