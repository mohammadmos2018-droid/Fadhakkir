package com.fadhakkir.app.data.remote

import com.fadhakkir.app.data.local.GeminiCacheDao
import com.fadhakkir.app.data.local.GeminiCacheEntity
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.delay
import kotlin.math.pow
import kotlin.random.Random

/**
 * Optional on-demand Gemini helper (NEVER used inside background notification triggers).
 * Mitigates 429 RESOURCE_EXHAUSTED via local Room caching + exponential backoff with jitter.
 */
class GeminiDhikrService(
    private val model: GenerativeModel?,
    private val cacheDao: GeminiCacheDao
) {
    suspend fun getCachedOrGenerate(promptKey: String, prompt: String): Result<String> {
        cacheDao.getResponse(promptKey)?.let { return Result.success(it) }

        val activeModel = model
            ?: return Result.failure(IllegalStateException("Gemini API key is not configured."))

        val maxAttempts = 4
        var lastError: Throwable? = null

        for (attempt in 0 until maxAttempts) {
            try {
                val text = activeModel.generateContent(prompt).text?.trim()
                    ?: return Result.failure(IllegalStateException("Empty Gemini response"))
                cacheDao.save(GeminiCacheEntity(promptKey = promptKey, responseText = text))
                return Result.success(text)
            } catch (e: Exception) {
                lastError = e
                val isRateLimited = e.message?.contains("429", ignoreCase = true) == true ||
                    e.message?.contains("RESOURCE_EXHAUSTED", ignoreCase = true) == true

                if (!isRateLimited || attempt == maxAttempts - 1) break

                val baseDelayMs = (1000.0 * 2.0.pow(attempt.toDouble())).toLong()
                val jitterMs = Random.nextLong(200L, 650L)
                delay(baseDelayMs + jitterMs)
            }
        }
        return Result.failure(lastError ?: RuntimeException("Gemini request failed"))
    }
}
