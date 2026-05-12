package com.kaushalya.karnataka.ai

import com.kaushalya.karnataka.data.db.entity.TradeCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor() {

    // ✅ Use a model your API key actually supports
    private val modelName = "gemini-2.5-flash-lite"
    private val apiKey   = "AIzaSyARnxowqVeCytKGkQHCMxFqnHI8BCzSJfs"
    private val apiUrl
        get() = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

    suspend fun cleanVoiceText(rawText: String, language: String = "en"): GeminiResult<String> {
        val langInstruction = if (language == "kn")
            "Respond ONLY in Kannada script (ಕನ್ನಡ)."
        else
            "Respond ONLY in clear, professional English."

        val prompt = """
            Clean up this voice-to-text for a Karnataka blue-collar worker app.
            Remove filler words, repetitions, and errors. Return one clean sentence.
            $langInstruction
            Do NOT add any explanation. Output ONLY the cleaned sentence.
            Raw text: "$rawText"
        """.trimIndent()

        return safeGenerate(prompt)
    }

    suspend fun generateServiceDescription(
        tradeCategory: TradeCategory,
        serviceTitle: String,
        language: String = "en"
    ): GeminiResult<String> {
        val langInstruction = if (language == "kn")
            "Write ONLY in Kannada script (ಕನ್ನಡ)."
        else
            "Write ONLY in clear English."

        val prompt = """
            Write a 2-3 sentence professional service description for a government digital portfolio.
            Trade: ${tradeCategory.displayEn}, Service: "$serviceTitle", Region: Karnataka, India.
            $langInstruction Output ONLY the description.
        """.trimIndent()

        return safeGenerate(prompt)
    }

    suspend fun suggestPricing(
        tradeCategory: TradeCategory,
        serviceTitle: String,
        district: String = "Karnataka"
    ): GeminiResult<PricingSuggestion> {
        val prompt = """
            Suggest a fair price range in INR for this Karnataka blue-collar service.
            Trade: ${tradeCategory.displayEn}, Service: "$serviceTitle", District: $district.
            Respond ONLY with JSON (no markdown):
            {"minPrice":<number>,"maxPrice":<number>,"unit":"<PER_HOUR|PER_DAY|PER_JOB|PER_UNIT>","reasoning":"<one sentence>"}
        """.trimIndent()

        return when (val raw = safeGenerate(prompt)) {
            is GeminiResult.Success -> {
                try { GeminiResult.Success(parsePricingJson(raw.data)) }
                catch (e: Exception) { GeminiResult.Error("Parse error: ${e.message}") }
            }
            is GeminiResult.Error -> raw
        }
    }

    suspend fun generateWorkerBio(
        name: String,
        trade: TradeCategory,
        yearsExperience: Int,
        location: String,
        language: String = "en"
    ): GeminiResult<String> {
        val langInstruction = if (language == "kn") "Write ONLY in Kannada." else "Write ONLY in English."
        val prompt = """
            Write a 2-3 sentence professional bio for a government worker portfolio.
            Name: $name, Trade: ${trade.displayEn}, Experience: $yearsExperience years, Location: $location Karnataka.
            $langInstruction Output ONLY the bio.
        """.trimIndent()
        return safeGenerate(prompt)
    }

    // ── Core REST call ────────────────────────────────────────────────────────
    private suspend fun safeGenerate(prompt: String): GeminiResult<String> =
        withContext(Dispatchers.IO) {
            try {
                val requestBody = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply { put("text", prompt) })
                            })
                        })
                    })
                    put("generationConfig", JSONObject().apply {
                        put("temperature", 0.4)
                        put("topP", 0.9)
                        put("maxOutputTokens", 512)
                    })
                }.toString()

                val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    doOutput = true
                    connectTimeout = 15_000
                    readTimeout = 30_000
                }

                OutputStreamWriter(conn.outputStream).use { it.write(requestBody) }

                val responseCode = conn.responseCode
                val responseText = if (responseCode == 200) {
                    conn.inputStream.bufferedReader().readText()
                } else {
                    val err = conn.errorStream?.bufferedReader()?.readText() ?: "No error body"
                    return@withContext GeminiResult.Error("HTTP $responseCode: $err")
                }

                val text = JSONObject(responseText)
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                    .trim()

                if (text.isBlank()) GeminiResult.Error("Empty response")
                else GeminiResult.Success(text)

            } catch (e: Exception) {
                GeminiResult.Error(e.message ?: "Unknown error")
            }
        }

    private fun parsePricingJson(json: String): PricingSuggestion {
        val clean = json.trim().removePrefix("```json").removeSuffix("```").trim()
        val min  = Regex(""""minPrice"\s*:\s*(\d+)""").find(clean)?.groupValues?.get(1)?.toDouble() ?: 0.0
        val max  = Regex(""""maxPrice"\s*:\s*(\d+)""").find(clean)?.groupValues?.get(1)?.toDouble() ?: 0.0
        val unit = Regex(""""unit"\s*:\s*"([^"]+)"""").find(clean)?.groupValues?.get(1) ?: "PER_JOB"
        val why  = Regex(""""reasoning"\s*:\s*"([^"]+)"""").find(clean)?.groupValues?.get(1) ?: ""
        return PricingSuggestion(min, max, unit, why)
    }
}

sealed class GeminiResult<out T> {
    data class Success<T>(val data: T) : GeminiResult<T>()
    data class Error(val message: String) : GeminiResult<Nothing>()
}

data class PricingSuggestion(
    val minPrice: Double,
    val maxPrice: Double,
    val unit: String,
    val reasoning: String
)
