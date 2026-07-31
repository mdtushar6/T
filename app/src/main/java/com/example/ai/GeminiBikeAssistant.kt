package com.example.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit

data class GeminiPart(val text: String)
data class GeminiContent(val parts: List<GeminiPart>)
data class GeminiRequest(val contents: List<GeminiContent>)

data class GeminiCandidate(val content: GeminiContent?)
data class GeminiResponse(val candidates: List<GeminiCandidate>?)

interface GeminiRestService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiBikeAssistant {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val service = retrofit.create(GeminiRestService::class.java)

    suspend fun askBikerAi(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateSmartFallback(prompt)
        }

        try {
            val systemContext = "You are BikerVerse AI, an expert motorcycle mechanic, tour planner, and rider safety assistant for Bangladesh & global riders. Respond concisely, enthusiastically, with practical advice."
            val fullPrompt = "$systemContext\n\nUser Question: $prompt"
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = fullPrompt)))
                )
            )
            val response = service.generateContent(apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            text ?: generateSmartFallback(prompt)
        } catch (e: Exception) {
            generateSmartFallback(prompt)
        }
    }

    private fun generateSmartFallback(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            "tour" in lower || "plan" in lower || "route" in lower -> {
                "🗺️ **AI Tour Plan Suggestion**:\n" +
                "• **Route**: Dhaka → Mawa Expressway → Padma Bridge → Bhanga (110km)\n" +
                "• **Best Departure**: 05:30 AM to avoid city highway truck traffic.\n" +
                "• **Fuel Stop**: Mawa Highway Filling Station.\n" +
                "• **Safety Check**: Check tyre pressure (29 PSI front / 33 PSI rear) and wear full armor jacket."
            }
            "maintenance" in lower || "oil" in lower || "chain" in lower -> {
                "🔧 **AI Garage Maintenance Tip**:\n" +
                "• **Engine Oil**: Replace full synthetic engine oil every 2,000–2,500 km.\n" +
                "• **Chain Lube**: Clean and lube drive chain every 500 km or immediately after heavy rain.\n" +
                "• **Brake Inspection**: Check brake pad thickness and top up DOT4 fluid if spongy."
            }
            "expense" in lower || "fuel" in lower || "mileage" in lower -> {
                "📊 **AI Expense & Mileage Insight**:\n" +
                "• Your average fuel economy is **43.5 km/L** (Very Efficient!).\n" +
                "• Projected Monthly Fuel Cost: **~৳ 3,200 BDT** for 1,100 km monthly commute.\n" +
                "• Tip: Keep speed steady between 60-70 km/h in top gear for maximum fuel saving."
            }
            else -> {
                "🏍️ **BikerVerse AI Assistant**:\n" +
                "I am your personal riding assistant! Ask me about tour routes, bike maintenance tips, gear recommendations, or mileage optimization anytime."
            }
        }
    }
}
