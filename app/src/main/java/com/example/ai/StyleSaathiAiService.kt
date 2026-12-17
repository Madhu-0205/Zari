package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "StyleSaathiAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GarmentRecognitionResult(
    val name: String,
    val category: String,
    val subcategory: String,
    val color: String,
    val fabric: String,
    val pattern: String,
    val fit: String,
    val occasions: List<String>,
    val seasons: List<String>,
    val careInstructions: String,
    val confidence: Double
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val suggestedGarmentIds: List<String> = emptyList(),
    val suggestedOutfitTitle: String? = null,
    val suggestedOccasion: String? = null,
    val compareProductId: String? = null,
    val suggestedFollowUps: List<String> = emptyList(),
    val occasionTag: String? = null,
    val isError: Boolean = false
)

sealed interface StreamChunk {
    data class Delta(val accumulatedText: String) : StreamChunk
    data class Completed(val fullText: String) : StreamChunk
}

open class StyleSaathiAiService {

    companion object {
        fun buildStylistContextPrompt(
            userPrompt: String,
            selectedOccasion: String?,
            wardrobe: List<Garment>,
            profile: UserProfile?
        ): String {
            val cleanOccasion = selectedOccasion?.trim()?.takeIf {
                it.isNotBlank() && !it.equals("All", ignoreCase = true)
            }
            val compactWardrobe = com.example.domain.OutfitEngine.selectRelevantWardrobeSubset(
                prompt = userPrompt,
                wardrobe = wardrobe,
                maxItems = 18,
                selectedOccasion = cleanOccasion
            )
            val wardrobeContext = compactWardrobe.joinToString("\n") { g ->
                val style = g.wearStyleCategory().label
                val occText = g.occasions.joinToString("/").ifBlank { "General" }
                val seasonText = g.seasons.joinToString("/").ifBlank { "All-Season" }
                "- id=${g.id} | ${g.name} [wearStyle=$style] (${g.category}/${g.subcategory.ifBlank { "Standard" }}, color=${g.color}, fabric=${g.fabric}, fit=${g.fit}, occasions=$occText, seasons=$seasonText, inLaundry=${g.inLaundry}, wearCount=${g.wearCount})"
            }.ifBlank { "No garments added yet." }

            val queryTokens = listOfNotNull(userPrompt, cleanOccasion)
                .joinToString(" ")
                .lowercase()
                .split(Regex("[^a-z0-9]+"))
                .filter { it.length >= 3 }
                .toSet()

            val prioritizedCatalog = com.example.data.model.CatalogData.products
                .sortedByDescending { product ->
                    val hay = "${product.name} ${product.brand} ${product.category.label} ${product.material} ${product.occasions.joinToString(" ")} ${product.aesthetics.joinToString(" ")}".lowercase()
                    queryTokens.count { it in hay }
                }
                .take(8)
            val catalogHint = prioritizedCatalog.joinToString("; ") { product ->
                val bestPrice = product.variants.mapNotNull { it.lowestPriceOffer?.totalPayableInr }.minOrNull()
                val priceTag = bestPrice?.let { ", ₹$it" }.orEmpty()
                "${product.id}=${product.name} (${product.brand}$priceTag, ${product.occasions.joinToString("/")})"
            }

            val profileSummary = buildString {
                append("User: ${profile?.preferredName?.ifBlank { "Guest" } ?: "Guest"}")
                append(", Presentation: ${profile?.presentationPreference ?: "Gender-Inclusive"}")
                append(", City/Climate: ${profile?.climateCity?.ifBlank { "Bengaluru" } ?: "Bengaluru"}")
                if (profile != null) {
                    if (profile.aesthetics.isNotEmpty()) {
                        append(", Aesthetics: ${profile.aesthetics.joinToString()}")
                    }
                    if (profile.occasions.isNotEmpty()) {
                        append(", Core Occasions: ${profile.occasions.joinToString()}")
                    }
                    if (profile.preferredBrands.isNotEmpty()) {
                        append(", Preferred Labels: ${profile.preferredBrands.joinToString()}")
                    }
                    if (profile.spendingTier.isNotBlank()) {
                        append(", Spending preference: ${profile.spendingTier}")
                    }
                    if (profile.stylingGoals.isNotEmpty()) {
                        append(", Styling Goals: ${profile.stylingGoals.joinToString()}")
                    }
                }
            }

            val occasionLine = cleanOccasion?.let {
                "\nTarget Occasion Focus: $it (prioritize silhouette, textile breathability, footwear, and Indian craft balance suited for $it)"
            }.orEmpty()

            return """
                Context:
                $profileSummary$occasionLine
                Available Wardrobe (subset of ${wardrobe.count { !it.archived }} active pieces; ready=${wardrobe.count { !it.archived && !it.inLaundry }}):
                $wardrobeContext
                Demo Catalog References (optional for Smart Buy gap comparisons):
                $catalogHint

                User Request:
                $userPrompt
            """.trimIndent()
        }
    }

    private fun buildStylistSystemInstruction(): Content = content {
        text(
            """
            You are AI Saathi, a warm, authoritative Indian & global personal fashion stylist for StyleSaathi.
            Rules you must strictly follow:
            1. Ground every owned-item recommendation ONLY in the user's provided wardrobe list (use exact item names and IDs). Never invent garments the user does not own.
            2. Respect laundry status (`inLaundry=true`) and never recommend items currently in laundry.
            3. Clearly distinguish OWNED wardrobe items from optional NEW catalog gap ideas.
            4. Never judge the user's body, skin tone, gender expression, or budget.
            5. Bring deep Indian fashion & textile mastery: Kurta, Bandhgala, Nehru Jacket, Saree, Lehenga, Anarkali, Dupatta drape, Dhoti/Palazzo, Jutti/Kolhapuri/Loafer pairing, Chanderi/Khadi/Mulmul/Raw Silk climate comfort, and refined Indo-Western fusion balance across Ethnic, Western, and Fusion wear.
            6. Tailor every look explicitly to the user's Target Occasion Focus (if provided), local city climate, and aesthetic preferences.
            7. Keep explanations crisp, editorial, and practical (2-4 concise paragraphs or bulleted outfit breakdowns: Hero Piece + Base/Bottom + Layer/Drape + Footwear/Accent).
            8. At the very end of your response, if you built an outfit from owned items, append one structured line:
               OUTFIT_IDS: id1, id2, id3 | TITLE: <short editorial title> | OCCASION: <occasion>
               If comparing or recommending a new piece from the provided catalog IDs, optionally add:
               COMPARE_PRODUCT: <catalog_product_id>
               Always end with 2-3 tailored short follow-up prompt options separated by semicolons:
               FOLLOW_UPS: Make it more festive; Swap footwear; Adapt for monsoon
            """.trimIndent()
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = buildStylistSystemInstruction(),
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val recognitionSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Concise descriptive garment name, e.g. Ivory Chanderi Silk Kurta"),
            "category" to Schema.enumeration(
                values = GarmentCategory.entries.map { it.label },
                description = "Primary garment category"
            ),
            "subcategory" to Schema.string(description = "Specific garment type e.g. Kurta, Overshirt, Saree, Sneakers"),
            "color" to Schema.string(description = "Primary color name"),
            "fabric" to Schema.string(description = "Estimated fabric or material e.g. Cotton, Silk, Denim, Leather"),
            "pattern" to Schema.string(description = "Pattern e.g. Solid, Checks, Floral, Zari Border, Striped"),
            "fit" to Schema.string(description = "Fit e.g. Tailored, Regular, Relaxed, Oversized"),
            "occasions" to Schema.array(items = Schema.string(), description = "1 to 3 suitable occasions"),
            "seasons" to Schema.array(items = Schema.string(), description = "1 to 2 suitable seasons"),
            "careInstructions" to Schema.string(description = "Concise garment care tip"),
            "confidence" to Schema.double(description = "Honest visual confidence score between 0.0 and 1.0")
        )
    )

    private fun recognitionConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = recognitionSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = recognitionConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = recognitionConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    open fun streamStylistReply(
        userPrompt: String,
        history: List<AiChatMessage>,
        wardrobe: List<Garment>,
        profile: UserProfile?,
        selectedOccasion: String? = null
    ): Flow<StreamChunk> = flow {
        val chatHistory = history.takeLast(6).filter { !it.isError && it.text.isNotBlank() }.map { msg ->
            content(if (msg.isUser) "user" else "model") { text(msg.text) }
        }

        val augmentedPrompt = buildStylistContextPrompt(
            userPrompt = userPrompt,
            selectedOccasion = selectedOccasion,
            wardrobe = wardrobe,
            profile = profile
        )

        val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(augmentedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(StreamChunk.Delta(buffer.toString()))
                }
            }
            buffer.toString()
        }
        if (fullText.isBlank()) {
            throw IllegalStateException("AI Saathi returned an empty response.")
        }
        emit(StreamChunk.Completed(fullText))
    }

    open suspend fun recognizeGarmentFromBitmap(bitmap: Bitmap): GarmentRecognitionResult {
        val scaled = scaleBitmapForAi(bitmap)
        val prompt = content {
            image(scaled)
            text(
                "Identify this garment or fashion item accurately for a digital wardrobe catalog. " +
                    "If the image is unclear or not clothing, lower confidence accordingly."
            )
        }

        val jsonText = runWithFallback(primaryVisionModel, fallbackVisionModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Garment recognition returned an empty response.")
        }

        val json = JSONObject(jsonText)
        val occArr = json.optJSONArray("occasions")
        val occasions = if (occArr != null) {
            (0 until occArr.length()).mapNotNull { occArr.optString(it).takeIf { s -> s.isNotBlank() } }
        } else listOf("Everyday")

        val seaArr = json.optJSONArray("seasons")
        val seasons = if (seaArr != null) {
            (0 until seaArr.length()).mapNotNull { seaArr.optString(it).takeIf { s -> s.isNotBlank() } }
        } else listOf("All-Season")

        return GarmentRecognitionResult(
            name = json.optString("name", "Recognized Garment"),
            category = json.optString("category", GarmentCategory.TOPS.label),
            subcategory = json.optString("subcategory", ""),
            color = json.optString("color", "Ivory"),
            fabric = json.optString("fabric", "Cotton"),
            pattern = json.optString("pattern", "Solid"),
            fit = json.optString("fit", "Regular"),
            occasions = occasions,
            seasons = seasons,
            careInstructions = json.optString("careInstructions", "Gentle wash recommended"),
            confidence = json.optDouble("confidence", 0.5).coerceIn(0.0, 1.0)
        )
    }

    private fun scaleBitmapForAi(bitmap: Bitmap, maxDim: Int = 1024): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / maxOf(w, h).toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
