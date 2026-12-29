package com.example.nomadcompass.util.extractor

import com.example.nomadcompass.BuildConfig
import com.example.nomadcompass.domain.model.DraftItineraryEvent
import com.example.nomadcompass.domain.model.ItineraryCategory
import com.example.nomadcompass.domain.model.UserTravelPreferences
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/**
 * AI-powered Itinerary Extractor using Google Gemini API (via Cloudflare Worker proxy when
 * GEMINI_PROXY_URL is configured, or local GEMINI_API_KEY for development).
 */
object GeminiItineraryParser {

    private val proxyClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun isProxyConfigured(): Boolean =
        BuildConfig.GEMINI_PROXY_URL.isNotBlank() &&
            BuildConfig.GEMINI_PROXY_URL.startsWith("https://", ignoreCase = true)

    /**
     * Checks if either the secure proxy URL or a local Gemini API key is configured.
     */
    fun isApiKeyConfigured(): Boolean {
        return isProxyConfigured() || (
            BuildConfig.GEMINI_API_KEY.isNotBlank() &&
                !BuildConfig.GEMINI_API_KEY.contains("YOUR_GEMINI_API_KEY", ignoreCase = true)
            )
    }

    /**
     * Parses raw itinerary text, emails, or booking receipts using Gemini AI into structured draft events.
     *
     * @param rawText Extracted text from PDF, HTML, screenshot, or user paste.
     * @param tripContext Optional country/destination or dates context to improve extraction accuracy.
     * @return Result containing list of [DraftItineraryEvent].
     */
    suspend fun parseItinerary(
        rawText: String,
        tripContext: String = ""
    ): Result<List<DraftItineraryEvent>> = withContext(Dispatchers.IO) {
        if (!isApiKeyConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Gemini API key is not configured. Please add GEMINI_API_KEY to your local.properties file.")
            )
        }

        if (rawText.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("Input text for itinerary parsing is empty.")
            )
        }

        try {
            val prompt = """
                You are an expert travel assistant. Extract all travel reservations, bookings, flights, hotels, tours, activities, transit, and dining from the following document or email.
                ${if (tripContext.isNotBlank()) "Trip destination/context: $tripContext" else ""}
                
                Strictly output a JSON array of objects with the following schema:
                [
                  {
                    "title": "Flight to Tokyo (JL 001)",
                    "category": "FLIGHT", // strictly one of: FLIGHT, ACCOMMODATION, ACTIVITY, TRANSPORT, RESTAURANT, OTHER
                    "location": "Haneda Airport, Tokyo",
                    "startDateTime": "2026-11-20T10:00:00", // ISO-8601 or best readable date/time (e.g. 2026-11-20 10:00)
                    "endDateTime": "2026-11-20T14:30:00",
                    "confirmationCode": "ABC123XYZ",
                    "notes": "Terminal 3, Seat 18K"
                  }
                ]

                Document Text:
                \"\"\"
                $rawText
                \"\"\"
            """.trimIndent()

            val jsonText = generateWithFallback(prompt, temperature = 0.2f)

            if (jsonText.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Gemini returned an empty response.")
                )
            }

            val parsedEvents = parseJsonToDraftEvents(jsonText, rawText)
            Result.success(parsedEvents)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generates a curated, sequential travel itinerary for a specific country with optional place/activity references.
     *
     * @param countryName Destination country (e.g. Japan, Italy, Thailand).
     * @param placesOrPreferences Optional comma-separated places, cities, or travel preferences (e.g. "Tokyo, Kyoto, Mount Fuji").
     * @param durationDays Number of days for the itinerary (e.g. 3, 5, 7, 10).
     * @return Result containing list of [DraftItineraryEvent].
     */
    suspend fun generateItineraryForCountry(
        countryName: String,
        placesOrPreferences: String = "",
        durationDays: Int = 5,
        startDate: String = "",
        endDate: String = "",
        travelPreferences: UserTravelPreferences = UserTravelPreferences()
    ): Result<List<DraftItineraryEvent>> = withContext(Dispatchers.IO) {
        if (!isApiKeyConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Gemini API key is not configured. Please add GEMINI_API_KEY to your local.properties file.")
            )
        }

        try {
            val dateContext = if (startDate.isNotBlank() && endDate.isNotBlank()) {
                " from $startDate to $endDate"
            } else if (startDate.isNotBlank()) {
                " starting on $startDate"
            } else ""

            val vibeDirective = "Traveler Vibe: ${travelPreferences.mood.title}. ${travelPreferences.mood.aiPromptDirective} Pace: ${travelPreferences.pace.label}. Budget tier: ${travelPreferences.budget.label}. Dietary preference: ${travelPreferences.dietary.label}."

            val prompt = """
                You are an expert travel planner. Create a realistic, highly enjoyable, day-by-day travel itinerary for a $durationDays-day trip to $countryName$dateContext.
                $vibeDirective
                ${if (placesOrPreferences.isNotBlank()) "Include these specific cities, attractions, or travel preferences: $placesOrPreferences" else ""}
                
                For each of the $durationDays days, generate 2-4 well-paced events (e.g., Morning Activity, Lunch/Dining, Afternoon Highlight, Evening Event or Accommodation check-in).
                
                Strictly output a JSON array of objects with the following schema:
                [
                  {
                    "title": "Visit Fushimi Inari Shrine (Day 1)",
                    "category": "ACTIVITY", // strictly one of: FLIGHT, ACCOMMODATION, ACTIVITY, TRANSPORT, RESTAURANT, OTHER
                    "location": "Kyoto, Japan",
                    "startDateTime": "Day 1 09:00 AM",
                    "endDateTime": "Day 1 12:00 PM",
                    "confirmationCode": "",
                    "notes": "Hike through thousands of vermilion torii gates. Best visited early morning."
                  }
                ]
            """.trimIndent()

            val jsonText = generateWithFallback(prompt, temperature = 0.5f)

            if (jsonText.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Gemini returned an empty itinerary response.")
                )
            }

            val parsedEvents = parseJsonToDraftEvents(jsonText, "Generated for $countryName")
            Result.success(parsedEvents)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun generateWithFallback(
        prompt: String,
        temperature: Float
    ): String {
        if (isProxyConfigured()) {
            return generateViaProxy(prompt, temperature)
        }

        val modelCandidates = listOf(
            "gemini-3.5-flash-lite",
            "gemini-flash-latest",
            "gemini-3.8-flash"
        )

        var lastException: Exception? = null

        for (modelName in modelCandidates) {
            for (attempt in 0 until 2) {
                try {
                    val generativeModel = GenerativeModel(
                        modelName = modelName,
                        apiKey = BuildConfig.GEMINI_API_KEY,
                        generationConfig = generationConfig {
                            responseMimeType = "application/json"
                            this.temperature = temperature
                        }
                    )
                    val response = withTimeout(25_000L) {
                        generativeModel.generateContent(prompt)
                    }
                    val text = response.text?.trim()
                    if (!text.isNullOrBlank()) {
                        return text
                    }
                } catch (e: Exception) {
                    lastException = e
                    if (isFatalClientError(e)) {
                        throw e
                    }
                }
                if (attempt == 0) {
                    delay(800L + Random.nextLong(400L))
                }
            }
        }
        throw IllegalStateException(
            "AI servers are busy right now. Please try again in a moment.",
            lastException
        )
    }

    private suspend fun generateViaProxy(
        prompt: String,
        temperature: Float
    ): String {
        val payload = JSONObject()
            .put("prompt", prompt)
            .put("temperature", temperature.toDouble())
            .toString()
        val mediaType = "application/json; charset=utf-8".toMediaType()
        var lastException: Exception? = null

        for (attempt in 0 until 3) {
            try {
                val request = Request.Builder()
                    .url(BuildConfig.GEMINI_PROXY_URL.trim())
                    .post(payload.toRequestBody(mediaType))
                    .build()

                proxyClient.newCall(request).execute().use { resp ->
                    val bodyStr = resp.body?.string().orEmpty()
                    if (resp.isSuccessful) {
                        val text = JSONObject(bodyStr).optString("text", "").trim()
                        if (text.isNotBlank()) return text
                    } else if (resp.code in listOf(400, 401, 403)) {
                        throw IllegalStateException("AI request rejected (${resp.code}).")
                    } else {
                        lastException = IllegalStateException("AI proxy error (${resp.code})")
                    }
                }
            } catch (e: Exception) {
                if (e is IllegalStateException && e.message?.startsWith("AI request rejected") == true) {
                    throw e
                }
                lastException = e
            }
            if (attempt < 2) {
                delay((800L shl attempt) + Random.nextLong(400L))
            }
        }
        throw IllegalStateException(
            "AI servers are busy right now. Please try again in a moment.",
            lastException
        )
    }

    private fun isFatalClientError(e: Exception): Boolean {
        val msg = e.message?.lowercase().orEmpty()
        return "api key" in msg || "permission denied" in msg || "401" in msg || "403" in msg || "400" in msg
    }

    private fun parseJsonToDraftEvents(jsonText: String, rawText: String): List<DraftItineraryEvent> {
        val events = mutableListOf<DraftItineraryEvent>()
        try {
            // Clean markdown code blocks if present (e.g. ```json ... ```)
            val cleanedJson = jsonText
                .replace(Regex("^```(?:json)?\\s*"), "")
                .replace(Regex("\\s*```$"), "")
                .trim()

            val jsonArray = if (cleanedJson.startsWith("[")) {
                JSONArray(cleanedJson)
            } else if (cleanedJson.startsWith("{")) {
                val obj = JSONObject(cleanedJson)
                obj.optJSONArray("events") ?: obj.optJSONArray("itinerary") ?: JSONArray().put(obj)
            } else {
                JSONArray()
            }

            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.optJSONObject(i) ?: continue
                val title = item.optString("title", "").trim()
                if (title.isBlank()) continue

                val categoryStr = item.optString("category", "OTHER").trim()
                val category = ItineraryCategory.fromString(categoryStr)
                val location = item.optString("location", "").trim()
                val startDateTime = item.optString("startDateTime", "").trim()
                val endDateTime = item.optString("endDateTime", "").trim()
                val confirmationCode = item.optString("confirmationCode", "").trim()
                val notes = item.optString("notes", "").trim()

                events.add(
                    DraftItineraryEvent(
                        title = title,
                        category = category,
                        location = location,
                        startDateTime = startDateTime,
                        endDateTime = endDateTime,
                        confirmationCode = confirmationCode,
                        notes = notes,
                        rawSnippet = rawText.take(120),
                        confidenceScore = 0.95f,
                        isSelected = true
                    )
                )
            }
        } catch (e: Exception) {
            // Fallback: Return empty list if parsing JSON failed
        }
        return events
    }
}
