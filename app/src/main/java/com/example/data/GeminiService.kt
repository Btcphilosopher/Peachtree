package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // Moshi classes to parse the response
    data class GeminiRequestJson(val contents: List<ContentJson>)
    data class ContentJson(val role: String? = null, val parts: List<PartJson>)
    data class PartJson(val text: String)

    data class GeminiResponseJson(val candidates: List<CandidateJson>?)
    data class CandidateJson(val content: ContentJson?)

    /**
     * Sends a query to Gemini and returns the model response.
     */
    suspend fun queryAssistant(userPrompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is blank/default placeholder. Returning local seed recommendations.")
            return@withContext getOfflineResponse(userPrompt)
        }

        val systemPrompt = """
            You are Peachtree's AI City Assistant, the digital heartbeat of Metropolitan Atlanta. 
            You help local residents, business owners, and visitors with discoverability, recommendations, events, traffic, transit (MARTA), and details for Atlanta neighborhoods (Midtown, Buckhead, Virginia-Highland, Old Fourth Ward, Decatur, etc.).
            Keep your responses concise (under 3-4 paragraphs), neighborly, friendly, and extremely civic-minded. 
            Use formatting like lists, bold text, or line breaks to keep reading easy on mobile.
            Never refer to yourself as an inanimate system or general LLM unless asked; speak like an Atlanta local who loves the city.
        """.trimIndent()

        // Build request payload
        val requestJsonObj = GeminiRequestJson(
            contents = listOf(
                ContentJson(role = "user", parts = listOf(PartJson(text = "$systemPrompt\n\nUser request: $userPrompt")))
            )
        )

        val adapter = moshi.adapter(GeminiRequestJson::class.java)
        val payloadString = adapter.toJson(requestJsonObj)

        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(payloadString.toRequestBody("application/json".toMediaType()))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string()
                if (!response.isSuccessful) {
                    val errMsg = "HTTP error ${response.code}: $body"
                    Log.e(TAG, errMsg)
                    return@withContext getOfflineResponse(userPrompt)
                }

                if (body != null) {
                    val responseAdapter = moshi.adapter(GeminiResponseJson::class.java)
                    val result = responseAdapter.fromJson(body)
                    val textGenerated = result?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    if (!textGenerated.isNullOrBlank()) {
                        return@withContext textGenerated
                    }
                }
                return@withContext "I searched Atlanta's wire networks but couldn't verify an response right now. Please try again, neighbor!"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying Gemini API", e)
            return@withContext getOfflineResponse(userPrompt)
        }
    }

    /**
     * High-quality offline matching for testing or fallback when API key is missing.
     * Fits perfectly with Atlanta's local touch!
     */
    private fun getOfflineResponse(prompt: String): String {
        val query = prompt.lowercase()
        return when {
            query.contains("festival") || query.contains("weekend") -> {
                """
                **🍑 Atlanta Festivals & Weekend Highlights**
                This weekend is jam-packed with local flavor! Here is what's happening around town:
                
                • **Virginia-Highland Summerfest**: Live blues music, local designer displays, and great street food are taking over Virginia Ave.
                • **Piedmont Park Green Market**: Grab fresh farm yields, local honey, and coffee on Saturday from 9:00 AM to 1:00 PM.
                • **Mercedes-Benz Stadium**: Catch the Atlanta United home game with passionate tailgates beginning early in 'The Gulch'.
                
                *Tip: MARTA transit is highly recommended to beat the local parking squeeze near Midtown!*
                """.trimIndent()
            }
            query.contains("restaurant") || query.contains("eat") || query.contains("food") -> {
                """
                **🍴 Hot Culinary Spots in Atlanta**
                Atlanta's food scene is legendary! Here are the latest hot recommendations:
                
                1. **Lazy Betty (Midtown)**: Indulge in their fresh tasting menus featuring the famous Georgia Peach & caviar pairings.
                2. **Ponce City Market Food Hall (O4W)**: Great variety from H&F Burgers, Hop’s Fried Chicken, to gourmet cookie vendors.
                3. **Brick Store Pub (Decatur)**: The premier spot for Belgian farmhouse drafts and artisanal frites.
                
                What neighborhood are you in? I can give you some closer options!
                """.trimIndent()
            }
            query.contains("traffic") || query.contains("transit") || query.contains("marta") -> {
                """
                **🚗 Atlanta Traffic & Transit Pulse**
                • **I-75 North near Howell Mill Rd**: Delays reported due to a fallen tree block. Commute backlog is currently around 45 minutes; please seek secondary routes such as Northside Dr.
                • **MARTA updates**: Running full weekend schedules. The North-South line is highly effective for getting directly to the Mercedes-Benz sports stadium!
                • **Beltline Eastside Trail**: Highly congested with pedestrians. Use cautious speeds if on a scooter or bicycle.
                """.trimIndent()
            }
            query.contains("sports") || query.contains("united") || query.contains("falcons") -> {
                """
                **⚽️ Atlanta Sports Central**
                Big sports pulse today:
                • **Atlanta United FC** is hosting New York tonight at Mercedes-Benz Stadium (7:30 PM). Connect with supporters tailgating in the Gulch!
                • **Atlanta Falcons** are conducting summer offseason strength drills at the Flowery Branch complex. Season ticket tiers are now active.
                
                Are you looking for matchday tickets or a great Midtown sports bar recommendation?
                """.trimIndent()
            }
            else -> {
                """
                **🍑 Peachtree AI Assistant**
                I am Atlanta's local digital pulse! Ask me anything about Atlanta's neighborhoods, upcoming events, traffic alerts, culinary hotspots, or local marketplace listings.
                
                *You can prompt me about: "Tell me about festivals this weekend," "Where is the best place to eat in Decatur," or "What is the traffic looking like on Interstate 75?"*
                """.trimIndent()
            }
        }
    }
}
