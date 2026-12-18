package com.example.data.model

import androidx.annotation.Keep
import com.example.core.sanitizeGarmentImageUri
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class GarmentCategory(val label: String) {
    ETHNIC("Ethnic"),
    SETS("Dresses & Sets"),
    TOPS("Tops"),
    BOTTOMS("Bottoms"),
    OUTERWEAR("Outerwear"),
    FOOTWEAR("Footwear"),
    ACCESSORIES("Accessories");

    companion object {
        fun fromLabel(raw: String?): GarmentCategory =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: ETHNIC
    }
}

enum class WearStyleCategory(val label: String) {
    ETHNIC("Ethnic"),
    FUSION("Fusion"),
    WESTERN("Western");

    companion object {
        private val fusionKeywords = listOf(
            "fusion", "indo-western", "indowestern", "bandhgala", "nehru",
            "mandarin", "khadi", "overshirt", "kaftan", "co-ord", "coord",
            "palazzo", "culotte", "dhoti pant", "tunic", "11.11", "nicobar"
        )
        private val ethnicKeywords = listOf(
            "kurta", "kurti", "saree", "sari", "lehenga", "anarkali",
            "sherwani", "dupatta", "chanderi", "banarasi", "katan",
            "kanjeevaram", "patola", "jutti", "mojari", "kolhapuri",
            "salwar", "churidar", "dhoti", "achkan", "ethnic",
            "puja", "sangeet", "mehendi"
        )

        fun classify(garment: Garment): WearStyleCategory {
            val occasionTokens = garment.occasions.map { it.trim().lowercase() }
            when {
                occasionTokens.any { it == "fusion" || it == "indo-western" || it == "indowestern" } -> return FUSION
                occasionTokens.any { it == "ethnic" || it == "ethnic wear" } -> return ETHNIC
                occasionTokens.any { it == "western" || it == "western wear" } -> return WESTERN
            }

            val searchable = listOf(
                garment.category,
                garment.subcategory,
                garment.name,
                garment.fabric,
                garment.brand,
                garment.occasions.joinToString(" ")
            ).joinToString(" ").lowercase()

            return when {
                fusionKeywords.any { searchable.contains(it) } -> FUSION
                garment.category.equals(GarmentCategory.ETHNIC.label, ignoreCase = true) -> ETHNIC
                ethnicKeywords.any { searchable.contains(it) } -> ETHNIC
                else -> WESTERN
            }
        }
    }
}

enum class OutfitSource(val wireValue: String) {
    AI_SAATHI("AI_SAATHI"),
    STYLE_STUDIO("STYLE_STUDIO"),
    TODAY_ENGINE("TODAY_ENGINE");

    companion object {
        fun fromWire(raw: String?): OutfitSource =
            entries.firstOrNull { it.wireValue == raw } ?: TODAY_ENGINE
    }
}

enum class FeedbackAction(val wireValue: String) {
    SAVED("SAVED"),
    WORN("WORN"),
    REJECTED("REJECTED")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val preferredName: String = "Guest",
    val presentationPreference: String = "Gender-Inclusive",
    val aesthetics: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val lifestyle: String = "",
    val occasions: List<String> = emptyList(),
    val climateCity: String = "Bengaluru",
    val preferredBrands: List<String> = emptyList(),
    val spendingTier: String = "Balanced",
    val stylingGoals: List<String> = emptyList(),
    val sizeTop: String = "",
    val sizeBottom: String = "",
    val sizeFootwear: String = "",
    val initialJourney: String = "Style my existing clothes",
    val onboardingCompleted: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "preferredName" to preferredName.trim().ifBlank { "Zari Member" }.take(60),
            "presentationPreference" to presentationPreference.take(40),
            "aesthetics" to aesthetics.take(10),
            "categories" to categories.take(15),
            "lifestyle" to lifestyle.take(80),
            "occasions" to occasions.take(12),
            "climateCity" to climateCity.take(80),
            "preferredBrands" to preferredBrands.take(15),
            "spendingTier" to spendingTier.take(40),
            "stylingGoals" to stylingGoals.take(10),
            "sizeTop" to sizeTop.take(20),
            "sizeBottom" to sizeBottom.take(20),
            "sizeFootwear" to sizeFootwear.take(20),
            "initialJourney" to initialJourney.take(60),
            "onboardingCompleted" to onboardingCompleted,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "preferredName" to preferredName.trim().ifBlank { "Zari Member" }.take(60),
            "presentationPreference" to presentationPreference.take(40),
            "aesthetics" to aesthetics.take(10),
            "categories" to categories.take(15),
            "lifestyle" to lifestyle.take(80),
            "occasions" to occasions.take(12),
            "climateCity" to climateCity.take(80),
            "preferredBrands" to preferredBrands.take(15),
            "spendingTier" to spendingTier.take(40),
            "stylingGoals" to stylingGoals.take(10),
            "sizeTop" to sizeTop.take(20),
            "sizeBottom" to sizeBottom.take(20),
            "sizeFootwear" to sizeFootwear.take(20),
            "initialJourney" to initialJourney.take(60),
            "onboardingCompleted" to onboardingCompleted,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

fun sanitizeFirestoreDocId(raw: String, fallbackPrefix: String = "item"): String {
    val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").trim('_')
    return cleaned.ifBlank { fallbackPrefix }.take(128)
}

fun isValidFirestoreId(id: String): Boolean =
    id.length in 1..128 && id.all { it.isLetterOrDigit() || it == '_' || it == '-' }

@Keep
@IgnoreExtraProperties
data class Garment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = GarmentCategory.TOPS.label,
    val subcategory: String = "",
    val color: String = "Ivory",
    val colorHex: Long = 0xFFF7F5F0L,
    val fabric: String = "Cotton",
    val pattern: String = "Solid",
    val fit: String = "Regular",
    val brand: String = "",
    val occasions: List<String> = emptyList(),
    val seasons: List<String> = listOf("All-Season"),
    val condition: String = "Great",
    val careInstructions: String = "",
    val priceInr: Long = 0L,
    val purchaseDate: String = "",
    val favorite: Boolean = false,
    val inLaundry: Boolean = false,
    val archived: Boolean = false,
    val wearCount: Long = 0L,
    val lastWornDate: String = "",
    val imageUri: String = "",
    val drawableKey: String = "",
    val aiConfidence: Double = 0.0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "name" to name.trim().ifBlank { "Untitled Garment" }.take(100),
            "category" to category.trim().ifBlank { GarmentCategory.TOPS.label }.take(40),
            "subcategory" to subcategory.trim().take(50),
            "color" to color.trim().ifBlank { "Warm Ivory" }.take(40),
            "colorHex" to colorHex,
            "fabric" to fabric.trim().take(50),
            "pattern" to pattern.trim().take(40),
            "fit" to fit.trim().take(40),
            "brand" to brand.trim().take(60),
            "occasions" to occasions.map { it.trim() }.filter { it.isNotBlank() }.take(10),
            "seasons" to seasons.map { it.trim() }.filter { it.isNotBlank() }.take(6),
            "condition" to condition.trim().take(30),
            "careInstructions" to careInstructions.trim().take(120),
            "priceInr" to priceInr.coerceIn(0L, 10_000_000L),
            "purchaseDate" to purchaseDate.trim().take(30),
            "favorite" to favorite,
            "inLaundry" to inLaundry,
            "archived" to archived,
            "wearCount" to wearCount.coerceIn(0L, 100_000L),
            "lastWornDate" to lastWornDate.trim().take(30),
            "imageUri" to sanitizeGarmentImageUri(imageUri),
            "drawableKey" to drawableKey.trim().take(80),
            "aiConfidence" to aiConfidence.coerceIn(0.0, 1.0),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toEditMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "name" to name.trim().ifBlank { "Untitled Garment" }.take(100),
            "category" to category.trim().ifBlank { GarmentCategory.TOPS.label }.take(40),
            "subcategory" to subcategory.trim().take(50),
            "color" to color.trim().ifBlank { "Warm Ivory" }.take(40),
            "colorHex" to colorHex,
            "fabric" to fabric.trim().take(50),
            "pattern" to pattern.trim().take(40),
            "fit" to fit.trim().take(40),
            "brand" to brand.trim().take(60),
            "occasions" to occasions.map { it.trim() }.filter { it.isNotBlank() }.take(10),
            "seasons" to seasons.map { it.trim() }.filter { it.isNotBlank() }.take(6),
            "condition" to condition.trim().take(30),
            "careInstructions" to careInstructions.trim().take(120),
            "priceInr" to priceInr.coerceIn(0L, 10_000_000L),
            "purchaseDate" to purchaseDate.trim().take(30),
            "imageUri" to sanitizeGarmentImageUri(imageUri),
            "drawableKey" to drawableKey.trim().take(80),
            "aiConfidence" to aiConfidence.coerceIn(0.0, 1.0),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun wearStyleCategory(): WearStyleCategory = WearStyleCategory.classify(this)
}

@Keep
@IgnoreExtraProperties
data class SavedOutfit(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val occasion: String = "Everyday",
    val garmentIds: List<String> = emptyList(),
    val explanation: String = "",
    val styleNotes: String = "",
    val favorite: Boolean = false,
    val wearCount: Long = 0L,
    val source: String = OutfitSource.TODAY_ENGINE.wireValue,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val validIds = garmentIds.map { it.trim() }.filter { isValidFirestoreId(it) }.take(15)
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "title" to title.trim().ifBlank { "Curated Look" }.take(100),
            "occasion" to occasion.trim().ifBlank { "Everyday" }.take(50),
            "garmentIds" to validIds.ifEmpty { listOf("unassigned") },
            "explanation" to explanation.trim().take(500),
            "styleNotes" to styleNotes.trim().take(300),
            "favorite" to favorite,
            "wearCount" to wearCount.coerceIn(0L, 100_000L),
            "source" to OutfitSource.fromWire(source).wireValue,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> {
        val validIds = garmentIds.map { it.trim() }.filter { isValidFirestoreId(it) }.take(15)
        return mapOf(
            "title" to title.trim().ifBlank { "Curated Look" }.take(100),
            "occasion" to occasion.trim().ifBlank { "Everyday" }.take(50),
            "garmentIds" to validIds.ifEmpty { listOf("unassigned") },
            "explanation" to explanation.trim().take(500),
            "styleNotes" to styleNotes.trim().take(300),
            "favorite" to favorite,
            "wearCount" to wearCount.coerceIn(0L, 100_000L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class PlannerEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val occasion: String = "",
    val outfitId: String = "",
    val outfitTitle: String = "",
    val garmentIds: List<String> = emptyList(),
    val worn: Boolean = false,
    val tripName: String = "",
    val destinationCity: String = "",
    val notes: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "dateKey" to dateKey.trim().ifBlank { "unscheduled" }.take(20),
            "occasion" to occasion.trim().ifBlank { "Daily Plan" }.take(80),
            "outfitId" to outfitId.trim().takeIf { isValidFirestoreId(it) }.orEmpty(),
            "outfitTitle" to outfitTitle.trim().ifBlank { "Planned Outfit" }.take(100),
            "garmentIds" to garmentIds.map { it.trim() }.filter { isValidFirestoreId(it) }.take(15),
            "worn" to worn,
            "tripName" to tripName.trim().take(80),
            "destinationCity" to destinationCity.trim().take(60),
            "notes" to notes.trim().take(300),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "dateKey" to dateKey.trim().ifBlank { "unscheduled" }.take(20),
        "occasion" to occasion.trim().ifBlank { "Daily Plan" }.take(80),
        "outfitId" to outfitId.trim().takeIf { isValidFirestoreId(it) }.orEmpty(),
        "outfitTitle" to outfitTitle.trim().ifBlank { "Planned Outfit" }.take(100),
        "garmentIds" to garmentIds.map { it.trim() }.filter { isValidFirestoreId(it) }.take(15),
        "worn" to worn,
        "tripName" to tripName.trim().take(80),
        "destinationCity" to destinationCity.trim().take(60),
        "notes" to notes.trim().take(300),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class WishlistEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productName: String = "",
    val brand: String = "",
    val variantLabel: String = "",
    val targetPriceInr: Long = 0L,
    val currentBestPriceInr: Long = 0L,
    val alertEnabled: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "productId" to productId.trim().ifBlank { "unknown_product" }.take(80),
            "productName" to productName.trim().ifBlank { "Catalog Piece" }.take(120),
            "brand" to brand.trim().ifBlank { "Zari" }.take(60),
            "variantLabel" to variantLabel.trim().take(80),
            "targetPriceInr" to targetPriceInr.coerceIn(0L, 10_000_000L),
            "currentBestPriceInr" to currentBestPriceInr.coerceIn(0L, 10_000_000L),
            "alertEnabled" to alertEnabled,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "variantLabel" to variantLabel.trim().take(80),
        "targetPriceInr" to targetPriceInr.coerceIn(0L, 10_000_000L),
        "currentBestPriceInr" to currentBestPriceInr.coerceIn(0L, 10_000_000L),
        "alertEnabled" to alertEnabled,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class RecommendationFeedback(
    @DocumentId val id: String = "",
    val userId: String = "",
    val outfitSignature: String = "",
    val action: String = FeedbackAction.SAVED.wireValue,
    val occasion: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val normalizedAction = FeedbackAction.entries.firstOrNull { it.wireValue == action }?.wireValue
            ?: FeedbackAction.SAVED.wireValue
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "outfitSignature" to outfitSignature.trim().ifBlank { "untracked" }.take(120),
            "action" to normalizedAction,
            "occasion" to occasion.trim().take(60),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}
